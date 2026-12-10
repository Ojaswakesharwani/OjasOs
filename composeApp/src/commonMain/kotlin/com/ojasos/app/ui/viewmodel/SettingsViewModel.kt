package com.ojasos.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ojasos.app.data.local.prefs.SettingsStore
import com.ojasos.app.domain.copy.HinglishCopyDeck
import com.ojasos.app.domain.model.AssistantSettings
import com.ojasos.app.platform.CallScheduler
import com.ojasos.app.platform.HinglishTtsEngine
import com.ojasos.app.platform.PermissionChecker
import com.ojasos.app.platform.PermissionHealth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AssistantSettings = AssistantSettings(),
    val permissionHealth: PermissionHealth = PermissionHealth(
        postNotificationsGranted = true,
        exactAlarmGranted = true,
        fullScreenIntentGranted = true,
        batteryOptimizationIgnored = true
    )
)

class SettingsViewModel(
    private val settingsStore: SettingsStore,
    private val callScheduler: CallScheduler,
    private val ttsEngine: HinglishTtsEngine,
    private val permissionChecker: PermissionChecker
) : ViewModel() {

    private val _permissionHealth = MutableStateFlow(permissionChecker.checkHealth())

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsStore.settingsFlow,
        _permissionHealth
    ) { settings, health ->
        SettingsUiState(settings = settings, permissionHealth = health)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    init {
        ttsEngine.initialize()
    }

    fun refreshPermissions() {
        _permissionHealth.value = permissionChecker.checkHealth()
    }

    fun updateCallerName(name: String) {
        viewModelScope.launch {
            settingsStore.updateCallerName(name)
        }
    }

    fun updateCallWindow(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) {
        viewModelScope.launch {
            settingsStore.updateCallWindow(startHour, startMinute, endHour, endMinute)
            callScheduler.scheduleTonightRandomCall(settingsStore.getSettings())
        }
    }

    fun updateRetryInterval(minutes: Int) {
        viewModelScope.launch {
            settingsStore.updateRetryInterval(minutes)
        }
    }

    fun updateVoiceSpeechRate(rate: Float) {
        viewModelScope.launch {
            settingsStore.updateVoiceSpeechRate(rate)
        }
    }

    fun updateCustomAvatarUri(uri: String?) {
        viewModelScope.launch {
            settingsStore.updateCustomAvatarUri(uri)
        }
    }

    fun previewVoice() {
        val s = uiState.value.settings
        ttsEngine.speak(
            text = HinglishCopyDeck.voicePreviewSample(s.userName, s.callerName),
            speechRate = s.voiceSpeechRate
        )
    }

    fun triggerTestCallNow() {
        callScheduler.triggerTestCallNow()
    }

    fun requestNotifications() = permissionChecker.requestPostNotifications()
    fun openExactAlarmSettings() = permissionChecker.openExactAlarmSettings()
    fun openFullScreenIntentSettings() = permissionChecker.openFullScreenIntentSettings()
    fun requestBatteryExemption() = permissionChecker.requestBatteryOptimizationExemption()
}
