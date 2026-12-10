package com.ojasos.app.domain.model

data class AssistantSettings(
    val callerName: String = "Pippo",
    val userName: String = "Ojaswa",
    val callWindowStartHour: Int = 21,
    val callWindowStartMinute: Int = 30,
    val callWindowEndHour: Int = 22,
    val callWindowEndMinute: Int = 0,
    val retryIntervalMinutes: Int = 10,
    val maxNightAttempts: Int = 5,
    val voiceSpeechRate: Float = 0.94f,
    val customAvatarUri: String? = null
) {
    val formattedWindow: String
        get() = "${formatTime12h(callWindowStartHour, callWindowStartMinute)} – ${formatTime12h(callWindowEndHour, callWindowEndMinute)}"

    private fun formatTime12h(hour24: Int, minute: Int): String {
        val period = if (hour24 >= 12) "PM" else "AM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minStr = minute.toString().padStart(2, '0')
        return "$hour12:$minStr $period"
    }
}
