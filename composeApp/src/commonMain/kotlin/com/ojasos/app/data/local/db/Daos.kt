package com.ojasos.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ojasos.app.domain.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE scheduledDate = :date ORDER BY CASE priority WHEN 'FOCUS' THEN 0 WHEN 'STANDARD' THEN 1 ELSE 2 END, createdAt ASC")
    fun observeTasksForDate(date: LocalDate): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE scheduledDate = :date AND status = 'PENDING' ORDER BY CASE priority WHEN 'FOCUS' THEN 0 WHEN 'STANDARD' THEN 1 ELSE 2 END, createdAt ASC")
    suspend fun getPendingTasksForDate(date: LocalDate): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE scheduledDate < :today AND status = 'PENDING' ORDER BY scheduledDate ASC, createdAt ASC")
    fun observeUnverifiedPastTasks(today: LocalDate): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE scheduledDate < :today AND status = 'PENDING' ORDER BY scheduledDate ASC, createdAt ASC")
    suspend fun getUnverifiedPastTasks(today: LocalDate): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("UPDATE tasks SET status = :status, updatedAt = :updatedAt WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: Long, status: TaskStatus, updatedAt: Long)

    @Query("UPDATE tasks SET status = 'CARRIED_FORWARD', scheduledDate = :tomorrow, carryoverCount = carryoverCount + 1, updatedAt = :updatedAt WHERE id = :taskId")
    suspend fun carryOverTask(taskId: Long, tomorrow: LocalDate, updatedAt: Long)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: Long)
}

@Dao
interface NightCallSessionDao {
    @Query("SELECT * FROM night_call_sessions WHERE date = :date LIMIT 1")
    fun observeSessionForDate(date: LocalDate): Flow<NightCallSessionEntity?>

    @Query("SELECT * FROM night_call_sessions WHERE date = :date LIMIT 1")
    suspend fun getSessionForDate(date: LocalDate): NightCallSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: NightCallSessionEntity)
}

@Dao
interface EodReportDao {
    @Query("SELECT * FROM eod_reports ORDER BY date DESC")
    fun observeAllReports(): Flow<List<EodReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: EodReportEntity): Long
}
