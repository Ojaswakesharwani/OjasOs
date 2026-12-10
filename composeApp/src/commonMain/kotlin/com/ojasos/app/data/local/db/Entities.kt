package com.ojasos.app.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ojasos.app.domain.model.NightSessionStatus
import com.ojasos.app.domain.model.TaskPriority
import com.ojasos.app.domain.model.TaskStatus
import kotlinx.datetime.LocalDate

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val priority: TaskPriority = TaskPriority.STANDARD,
    val status: TaskStatus = TaskStatus.PENDING,
    val scheduledDate: LocalDate,
    val originalDate: LocalDate,
    val carryoverCount: Int = 0,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

@Entity(tableName = "night_call_sessions")
data class NightCallSessionEntity(
    @PrimaryKey
    val date: LocalDate,
    val scheduledTimestampMillis: Long,
    val attemptCount: Int = 0,
    val sessionStatus: NightSessionStatus = NightSessionStatus.SCHEDULED,
    val lastAttemptMillis: Long = 0L
)

@Entity(tableName = "eod_reports")
data class EodReportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val date: LocalDate,
    val completedCount: Int,
    val carriedForwardCount: Int,
    val droppedCount: Int,
    val callDurationSeconds: Int,
    val summaryText: String
)
