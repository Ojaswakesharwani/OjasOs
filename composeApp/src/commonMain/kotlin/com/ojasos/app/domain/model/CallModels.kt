package com.ojasos.app.domain.model

import kotlinx.datetime.LocalDate

enum class NightSessionStatus {
    SCHEDULED,
    RINGING,
    COMPLETED,
    MISSED_MAX_ATTEMPTS
}

data class NightCallSession(
    val date: LocalDate,
    val scheduledTimestampMillis: Long,
    val attemptCount: Int = 0,
    val sessionStatus: NightSessionStatus = NightSessionStatus.SCHEDULED,
    val lastAttemptMillis: Long = 0L
)

data class EodReport(
    val id: Long = 0L,
    val date: LocalDate,
    val completedCount: Int,
    val carriedForwardCount: Int,
    val droppedCount: Int,
    val callDurationSeconds: Int,
    val summaryText: String
)
