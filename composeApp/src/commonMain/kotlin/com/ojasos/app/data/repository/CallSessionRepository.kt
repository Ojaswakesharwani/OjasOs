package com.ojasos.app.data.repository

import com.ojasos.app.data.local.db.EodReportDao
import com.ojasos.app.data.local.db.EodReportEntity
import com.ojasos.app.data.local.db.NightCallSessionDao
import com.ojasos.app.data.local.db.NightCallSessionEntity
import com.ojasos.app.domain.model.EodReport
import com.ojasos.app.domain.model.NightCallSession
import com.ojasos.app.domain.model.NightSessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime

class CallSessionRepository(
    private val sessionDao: NightCallSessionDao,
    private val reportDao: EodReportDao
) {
    private fun todayDate(): LocalDate =
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

    fun observeTodaySession(): Flow<NightCallSession?> {
        return sessionDao.observeSessionForDate(todayDate()).map { it?.toDomain() }
    }

    fun observeYesterdaySession(): Flow<NightCallSession?> {
        val yesterday = todayDate().minus(1, DateTimeUnit.DAY)
        return sessionDao.observeSessionForDate(yesterday).map { it?.toDomain() }
    }

    suspend fun getOrCreateTodaySession(scheduledTimestampMillis: Long): NightCallSession {
        val today = todayDate()
        val existing = sessionDao.getSessionForDate(today)
        if (existing != null) return existing.toDomain()
        val created = NightCallSessionEntity(
            date = today,
            scheduledTimestampMillis = scheduledTimestampMillis,
            attemptCount = 0,
            sessionStatus = NightSessionStatus.SCHEDULED,
            lastAttemptMillis = 0L
        )
        sessionDao.upsertSession(created)
        return created.toDomain()
    }

    suspend fun recordAttempt(date: LocalDate, attemptCount: Int, status: NightSessionStatus) {
        val now = Clock.System.now().toEpochMilliseconds()
        val existing = sessionDao.getSessionForDate(date)
        val entity = existing?.copy(
            attemptCount = attemptCount,
            sessionStatus = status,
            lastAttemptMillis = now
        ) ?: NightCallSessionEntity(
            date = date,
            scheduledTimestampMillis = now,
            attemptCount = attemptCount,
            sessionStatus = status,
            lastAttemptMillis = now
        )
        sessionDao.upsertSession(entity)
    }

    suspend fun saveEodReport(
        completedCount: Int,
        carriedForwardCount: Int,
        droppedCount: Int,
        callDurationSeconds: Int,
        summaryText: String
    ) {
        val today = todayDate()
        reportDao.insertReport(
            EodReportEntity(
                date = today,
                completedCount = completedCount,
                carriedForwardCount = carriedForwardCount,
                droppedCount = droppedCount,
                callDurationSeconds = callDurationSeconds,
                summaryText = summaryText
            )
        )
        val existing = sessionDao.getSessionForDate(today)
        if (existing != null) {
            sessionDao.upsertSession(existing.copy(sessionStatus = NightSessionStatus.COMPLETED))
        }
    }

    fun observeReports(): Flow<List<EodReport>> =
        reportDao.observeAllReports().map { list ->
            list.map {
                EodReport(
                    id = it.id,
                    date = it.date,
                    completedCount = it.completedCount,
                    carriedForwardCount = it.carriedForwardCount,
                    droppedCount = it.droppedCount,
                    callDurationSeconds = it.callDurationSeconds,
                    summaryText = it.summaryText
                )
            }
        }

    private fun NightCallSessionEntity.toDomain() = NightCallSession(
        date = date,
        scheduledTimestampMillis = scheduledTimestampMillis,
        attemptCount = attemptCount,
        sessionStatus = sessionStatus,
        lastAttemptMillis = lastAttemptMillis
    )
}
