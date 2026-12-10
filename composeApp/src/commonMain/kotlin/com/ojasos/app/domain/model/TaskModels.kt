package com.ojasos.app.domain.model

import kotlinx.datetime.LocalDate

enum class TaskPriority(val label: String) {
    FOCUS("Focus"),
    STANDARD("Quick"),
    PERSONAL("Personal")
}

enum class TaskStatus {
    PENDING,
    COMPLETED,
    CARRIED_FORWARD,
    DROPPED
}

data class TaskItem(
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
