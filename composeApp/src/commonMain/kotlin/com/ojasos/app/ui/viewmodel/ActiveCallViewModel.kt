package com.ojasos.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ojasos.app.data.local.prefs.SettingsStore
import com.ojasos.app.data.repository.CallSessionRepository
import com.ojasos.app.data.repository.TaskRepository
import com.ojasos.app.domain.copy.HinglishCopyDeck
import com.ojasos.app.domain.model.AssistantSettings
import com.ojasos.app.domain.model.TaskItem
import com.ojasos.app.platform.CallScheduler
import com.ojasos.app.platform.HinglishTtsEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveCallUiState(
    val settings: AssistantSettings = AssistantSettings(),
    val queue: List<TaskItem> = emptyList(),
    val currentIndex: Int = 0,
    val callDurationSeconds: Int = 0,
    val isSpeakerOn: Boolean = true,
    val isMuted: Boolean = false,
    val currentSpeechText: String = "",
    val completedCount: Int = 0,
    val carriedForwardCount: Int = 0,
    val droppedCount: Int = 0,
    val isWrappingUp: Boolean = false,
    val callEnded: Boolean = false
) {
    val currentTask: TaskItem? get() = queue.getOrNull(currentIndex)
    val totalTasks: Int get() = queue.size
}

class ActiveCallViewModel(
    private val taskRepository: TaskRepository,
    private val callSessionRepository: CallSessionRepository,
    private val settingsStore: SettingsStore,
    private val ttsEngine: HinglishTtsEngine,
    private val callScheduler: CallScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActiveCallUiState())
    val uiState: StateFlow<ActiveCallUiState> = _uiState.asStateFlow()

    init {
        ttsEngine.initialize()
        startCallBriefing()
        startCallTimer()
    }

    private fun startCallTimer() {
        viewModelScope.launch {
            while (!_uiState.value.callEnded) {
                delay(1000L)
                _uiState.update { it.copy(callDurationSeconds = it.callDurationSeconds + 1) }
            }
        }
    }

    private fun startCallBriefing() {
        viewModelScope.launch {
            val settings = settingsStore.getSettings()
            val (pastPending, todayPending) = taskRepository.getCallBriefingTasks()
            val combinedQueue = pastPending + todayPending

            _uiState.update {
                it.copy(
                    settings = settings,
                    queue = combinedQueue,
                    currentIndex = 0
                )
            }

            if (combinedQueue.isEmpty()) {
                val emptyLine = HinglishCopyDeck.emptyState(settings.userName)
                _uiState.update { it.copy(currentSpeechText = emptyLine, isWrappingUp = true) }
                ttsEngine.speak(emptyLine, settings.voiceSpeechRate) {
                    viewModelScope.launch {
                        delay(1500L)
                        finishCallAndSaveReport()
                    }
                }
                return@launch
            }

            val greeting = if (pastPending.isNotEmpty()) {
                HinglishCopyDeck.greetingMissedLastNight(settings.userName, pastPending.size)
            } else {
                HinglishCopyDeck.greetingNormal(settings.userName, settings.callerName, todayPending.size)
            }

            _uiState.update { it.copy(currentSpeechText = greeting) }
            ttsEngine.speak(greeting, settings.voiceSpeechRate) {
                speakCurrentTask()
            }
        }
    }

    private fun speakCurrentTask() {
        val state = _uiState.value
        val task = state.currentTask ?: run {
            wrapUpCall()
            return
        }
        val line = HinglishCopyDeck.readingTask(task.title)
        _uiState.update { it.copy(currentSpeechText = line) }
        ttsEngine.speak(line, state.settings.voiceSpeechRate)
    }

    fun onMarkDone() {
        val state = _uiState.value
        val task = state.currentTask ?: return
        viewModelScope.launch {
            taskRepository.markCompleted(task.id)
            val feedback = HinglishCopyDeck.taskMarkedDone(state.currentIndex)
            val nextIdx = state.currentIndex + 1
            _uiState.update {
                it.copy(
                    completedCount = it.completedCount + 1,
                    currentIndex = nextIdx,
                    currentSpeechText = feedback
                )
            }
            ttsEngine.speak(feedback, state.settings.voiceSpeechRate) {
                if (nextIdx >= state.queue.size) wrapUpCall() else speakCurrentTask()
            }
        }
    }

    fun onCarryForward() {
        val state = _uiState.value
        val task = state.currentTask ?: return
        viewModelScope.launch {
            taskRepository.carryForwardToTomorrow(task.id)
            val feedback = HinglishCopyDeck.taskShiftedToTomorrow()
            val nextIdx = state.currentIndex + 1
            _uiState.update {
                it.copy(
                    carriedForwardCount = it.carriedForwardCount + 1,
                    currentIndex = nextIdx,
                    currentSpeechText = feedback
                )
            }
            ttsEngine.speak(feedback, state.settings.voiceSpeechRate) {
                if (nextIdx >= state.queue.size) wrapUpCall() else speakCurrentTask()
            }
        }
    }

    fun onDropTask() {
        val state = _uiState.value
        val task = state.currentTask ?: return
        viewModelScope.launch {
            taskRepository.dropTask(task.id)
            val feedback = HinglishCopyDeck.taskDropped()
            val nextIdx = state.currentIndex + 1
            _uiState.update {
                it.copy(
                    droppedCount = it.droppedCount + 1,
                    currentIndex = nextIdx,
                    currentSpeechText = feedback
                )
            }
            ttsEngine.speak(feedback, state.settings.voiceSpeechRate) {
                if (nextIdx >= state.queue.size) wrapUpCall() else speakCurrentTask()
            }
        }
    }

    private fun wrapUpCall() {
        val state = _uiState.value
        if (state.isWrappingUp) return
        val closing = HinglishCopyDeck.closingCall(
            userName = state.settings.userName,
            completedCount = state.completedCount,
            carriedCount = state.carriedForwardCount
        )
        _uiState.update { it.copy(isWrappingUp = true, currentSpeechText = closing) }
        ttsEngine.speak(closing, state.settings.voiceSpeechRate) {
            viewModelScope.launch {
                delay(2000L)
                finishCallAndSaveReport()
            }
        }
    }

    fun endCallManually() {
        ttsEngine.stop()
        viewModelScope.launch {
            finishCallAndSaveReport()
        }
    }

    private suspend fun finishCallAndSaveReport() {
        val state = _uiState.value
        if (state.callEnded) return
        callSessionRepository.saveEodReport(
            completedCount = state.completedCount,
            carriedForwardCount = state.carriedForwardCount,
            droppedCount = state.droppedCount,
            callDurationSeconds = state.callDurationSeconds,
            summaryText = "Completed ${state.completedCount}, Carried ${state.carriedForwardCount}, Dropped ${state.droppedCount}"
        )
        callScheduler.cancelAllPendingCalls()
        _uiState.update { it.copy(callEnded = true) }
    }

    fun toggleSpeaker() {
        val next = !_uiState.value.isSpeakerOn
        _uiState.update { it.copy(isSpeakerOn = next) }
        ttsEngine.setSpeakerphone(next)
    }

    fun toggleMute() {
        val next = !_uiState.value.isMuted
        _uiState.update { it.copy(isMuted = next) }
        ttsEngine.setMuted(next)
    }

    override fun onCleared() {
        super.onCleared()
        ttsEngine.stop()
    }
}
