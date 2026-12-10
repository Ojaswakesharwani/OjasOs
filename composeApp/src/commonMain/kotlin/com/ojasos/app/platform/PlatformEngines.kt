package com.ojasos.app.platform

import com.ojasos.app.domain.model.AssistantSettings

interface HinglishTtsEngine {
    fun initialize()
    fun speak(text: String, speechRate: Float, onDone: (() -> Unit)? = null)
    fun stop()
    fun setSpeakerphone(enabled: Boolean)
    fun setMuted(muted: Boolean)
    fun release()
}

interface CallScheduler {
    fun scheduleTonightRandomCall(settings: AssistantSettings)
    fun scheduleRetryCall(attemptNumber: Int, settings: AssistantSettings)
    fun cancelAllPendingCalls()
    fun triggerTestCallNow()
}

data class PermissionHealth(
    val postNotificationsGranted: Boolean,
    val exactAlarmGranted: Boolean,
    val fullScreenIntentGranted: Boolean,
    val batteryOptimizationIgnored: Boolean
)

interface PermissionChecker {
    fun checkHealth(): PermissionHealth
    fun requestPostNotifications()
    fun openExactAlarmSettings()
    fun openFullScreenIntentSettings()
    fun requestBatteryOptimizationExemption()
}
