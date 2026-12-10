package com.ojasos.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ojasos.app.data.local.prefs.SettingsStore
import com.ojasos.app.data.repository.CallSessionRepository
import com.ojasos.app.data.repository.TaskRepository
import com.ojasos.app.domain.model.AssistantSettings
import com.ojasos.app.domain.model.NightSessionStatus
import com.ojasos.app.domain.model.TaskItem
import com.ojasos.app.domain.model.TaskPriority
import com.ojasos.app.domain.model.TaskStatus
import com.ojasos.app.platform.CallScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayUiState(
    val settings: AssistantSettings = AssistantSettings(),
    val activeTasks: List<TaskItem> = emptyList(),
    val completedTasks: List<TaskItem> = emptyList(),
    val carriedOverTasks: List<TaskItem> = emptyList(),
    val unverifiedPastTasks: List<TaskItem> = emptyList(),
    val missedLastNight: Boolean = false
)

class TodayViewModel(
    private val taskRepository: TaskRepository,
    private val callSessionRepository: CallSessionRepository,
    private val settingsStore: SettingsStore,
    private val callScheduler: CallScheduler
) : ViewModel() {

    val uiState: StateFlow<TodayUiState> = combine(
        settingsStore.settingsFlow,
        taskRepository.observeTodayTasks(),
        taskRepository.observeUnverifiedPastTasks(),
        callSessionRepository.observeYesterdaySession()
    ) { settings, todayTasks, pastTasks, yesterdaySession ->
        val active = todayTasks.filter { it.status == TaskStatus.PENDING && it.carryoverCount == 0 }
        val carriedOver = todayTasks.filter { it.status == TaskStatus.PENDING && it.carryoverCount > 0 }
        val completed = todayTasks.filter { it.status == TaskStatus.COMPLETED }
        val missed = yesterdaySession?.sessionStatus == NightSessionStatus.MISSED_MAX_ATTEMPTS && pastTasks.isNotEmpty()

        TodayUiState(
            settings = settings,
            activeTasks = active,
            completedTasks = completed,
            carriedOverTasks = carriedOver,
            unverifiedPastTasks = pastTasks,
            missedLastNight = missed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState()
    )

    init {
        viewModelScope.launch {
            val settings = settingsStore.getSettings()
            callScheduler.scheduleTonightRandomCall(settings)
        }
    }

    fun addTask(title: String, notes: String, priority: TaskPriority) {
        if (title.isBlank()) return
        viewModelScope.launch {
            taskRepository.addTask(title, notes, priority)
        }
    }

    fun toggleTaskCompletion(task: TaskItem) {
        viewModelScope.launch {
            if (task.status == TaskStatus.COMPLETED) {
                taskRepository.markPending(task.id)
            } else {
                taskRepository.markCompleted(task.id)
            }
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            taskRepository.deleteTask(taskId)
        }
    }

    fun triggerCatchUpCallNow() {
        callScheduler.triggerTestCallNow()
    }
}
