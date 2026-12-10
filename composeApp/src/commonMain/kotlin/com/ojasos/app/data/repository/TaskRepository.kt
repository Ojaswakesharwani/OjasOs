package com.ojasos.app.data.repository

import com.ojasos.app.data.local.db.TaskDao
import com.ojasos.app.data.local.db.TaskEntity
import com.ojasos.app.domain.model.TaskItem
import com.ojasos.app.domain.model.TaskPriority
import com.ojasos.app.domain.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

class TaskRepository(
    private val taskDao: TaskDao
) {
    private fun todayDate(): LocalDate =
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

    fun observeTodayTasks(): Flow<List<TaskItem>> {
        val today = todayDate()
        return taskDao.observeTasksForDate(today).map { list -> list.map { it.toDomain() } }
    }

    fun observeUnverifiedPastTasks(): Flow<List<TaskItem>> {
        val today = todayDate()
        return taskDao.observeUnverifiedPastTasks(today).map { list -> list.map { it.toDomain() } }
    }

    suspend fun getCallBriefingTasks(): Pair<List<TaskItem>, List<TaskItem>> {
        val today = todayDate()
        val pastPending = taskDao.getUnverifiedPastTasks(today).map { it.toDomain() }
        val todayPending = taskDao.getPendingTasksForDate(today).map { it.toDomain() }
        return pastPending to todayPending
    }

    suspend fun addTask(title: String, notes: String = "", priority: TaskPriority = TaskPriority.STANDARD) {
        val now = Clock.System.now().toEpochMilliseconds()
        val today = todayDate()
        taskDao.insertTask(
            TaskEntity(
                title = title.trim(),
                notes = notes.trim(),
                priority = priority,
                status = TaskStatus.PENDING,
                scheduledDate = today,
                originalDate = today,
                carryoverCount = 0,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun markCompleted(taskId: Long) {
        val now = Clock.System.now().toEpochMilliseconds()
        taskDao.updateTaskStatus(taskId, TaskStatus.COMPLETED, now)
    }

    suspend fun markPending(taskId: Long) {
        val now = Clock.System.now().toEpochMilliseconds()
        taskDao.updateTaskStatus(taskId, TaskStatus.PENDING, now)
    }

    suspend fun carryForwardToTomorrow(taskId: Long) {
        val now = Clock.System.now().toEpochMilliseconds()
        val tomorrow = todayDate().plus(1, DateTimeUnit.DAY)
        taskDao.carryOverTask(taskId, tomorrow, now)
    }

    suspend fun dropTask(taskId: Long) {
        val now = Clock.System.now().toEpochMilliseconds()
        taskDao.updateTaskStatus(taskId, TaskStatus.DROPPED, now)
    }

    suspend fun deleteTask(taskId: Long) {
        taskDao.deleteTask(taskId)
    }

    private fun TaskEntity.toDomain(): TaskItem = TaskItem(
        id = id,
        title = title,
        notes = notes,
        priority = priority,
        status = status,
        scheduledDate = scheduledDate,
        originalDate = originalDate,
        carryoverCount = carryoverCount,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
