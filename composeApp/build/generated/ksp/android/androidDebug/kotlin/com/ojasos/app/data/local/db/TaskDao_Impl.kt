package com.ojasos.app.`data`.local.db

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.ojasos.app.domain.model.TaskPriority
import com.ojasos.app.domain.model.TaskStatus
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class TaskDao_Impl(
  __db: RoomDatabase,
) : TaskDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTaskEntity: EntityInsertAdapter<TaskEntity>

  private val __converters: Converters = Converters()

  private val __updateAdapterOfTaskEntity: EntityDeleteOrUpdateAdapter<TaskEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfTaskEntity = object : EntityInsertAdapter<TaskEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `tasks` (`id`,`title`,`notes`,`priority`,`status`,`scheduledDate`,`originalDate`,`carryoverCount`,`createdAt`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TaskEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.notes)
        val _tmp: String = __converters.fromTaskPriority(entity.priority)
        statement.bindText(4, _tmp)
        val _tmp_1: String = __converters.fromTaskStatus(entity.status)
        statement.bindText(5, _tmp_1)
        val _tmp_2: String = __converters.fromLocalDate(entity.scheduledDate)
        statement.bindText(6, _tmp_2)
        val _tmp_3: String = __converters.fromLocalDate(entity.originalDate)
        statement.bindText(7, _tmp_3)
        statement.bindLong(8, entity.carryoverCount.toLong())
        statement.bindLong(9, entity.createdAt)
        statement.bindLong(10, entity.updatedAt)
      }
    }
    this.__updateAdapterOfTaskEntity = object : EntityDeleteOrUpdateAdapter<TaskEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `tasks` SET `id` = ?,`title` = ?,`notes` = ?,`priority` = ?,`status` = ?,`scheduledDate` = ?,`originalDate` = ?,`carryoverCount` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: TaskEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.notes)
        val _tmp: String = __converters.fromTaskPriority(entity.priority)
        statement.bindText(4, _tmp)
        val _tmp_1: String = __converters.fromTaskStatus(entity.status)
        statement.bindText(5, _tmp_1)
        val _tmp_2: String = __converters.fromLocalDate(entity.scheduledDate)
        statement.bindText(6, _tmp_2)
        val _tmp_3: String = __converters.fromLocalDate(entity.originalDate)
        statement.bindText(7, _tmp_3)
        statement.bindLong(8, entity.carryoverCount.toLong())
        statement.bindLong(9, entity.createdAt)
        statement.bindLong(10, entity.updatedAt)
        statement.bindLong(11, entity.id)
      }
    }
  }

  public override suspend fun insertTask(task: TaskEntity): Long = performSuspending(__db, false,
      true) { _connection ->
    val _result: Long = __insertAdapterOfTaskEntity.insertAndReturnId(_connection, task)
    _result
  }

  public override suspend fun updateTask(task: TaskEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __updateAdapterOfTaskEntity.handle(_connection, task)
  }

  public override fun observeTasksForDate(date: LocalDate): Flow<List<TaskEntity>> {
    val _sql: String =
        "SELECT * FROM tasks WHERE scheduledDate = ? ORDER BY CASE priority WHEN 'FOCUS' THEN 0 WHEN 'STANDARD' THEN 1 ELSE 2 END, createdAt ASC"
    return createFlow(__db, false, arrayOf("tasks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: String = __converters.fromLocalDate(date)
        _stmt.bindText(_argIndex, _tmp)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _cursorIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _cursorIndexOfScheduledDate: Int = getColumnIndexOrThrow(_stmt, "scheduledDate")
        val _cursorIndexOfOriginalDate: Int = getColumnIndexOrThrow(_stmt, "originalDate")
        val _cursorIndexOfCarryoverCount: Int = getColumnIndexOrThrow(_stmt, "carryoverCount")
        val _cursorIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _cursorIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<TaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_cursorIndexOfTitle)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_cursorIndexOfNotes)
          val _tmpPriority: TaskPriority
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfPriority)
          _tmpPriority = __converters.toTaskPriority(_tmp_1)
          val _tmpStatus: TaskStatus
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_cursorIndexOfStatus)
          _tmpStatus = __converters.toTaskStatus(_tmp_2)
          val _tmpScheduledDate: LocalDate
          val _tmp_3: String
          _tmp_3 = _stmt.getText(_cursorIndexOfScheduledDate)
          _tmpScheduledDate = __converters.toLocalDate(_tmp_3)
          val _tmpOriginalDate: LocalDate
          val _tmp_4: String
          _tmp_4 = _stmt.getText(_cursorIndexOfOriginalDate)
          _tmpOriginalDate = __converters.toLocalDate(_tmp_4)
          val _tmpCarryoverCount: Int
          _tmpCarryoverCount = _stmt.getLong(_cursorIndexOfCarryoverCount).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_cursorIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_cursorIndexOfUpdatedAt)
          _item =
              TaskEntity(_tmpId,_tmpTitle,_tmpNotes,_tmpPriority,_tmpStatus,_tmpScheduledDate,_tmpOriginalDate,_tmpCarryoverCount,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getPendingTasksForDate(date: LocalDate): List<TaskEntity> {
    val _sql: String =
        "SELECT * FROM tasks WHERE scheduledDate = ? AND status = 'PENDING' ORDER BY CASE priority WHEN 'FOCUS' THEN 0 WHEN 'STANDARD' THEN 1 ELSE 2 END, createdAt ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: String = __converters.fromLocalDate(date)
        _stmt.bindText(_argIndex, _tmp)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _cursorIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _cursorIndexOfScheduledDate: Int = getColumnIndexOrThrow(_stmt, "scheduledDate")
        val _cursorIndexOfOriginalDate: Int = getColumnIndexOrThrow(_stmt, "originalDate")
        val _cursorIndexOfCarryoverCount: Int = getColumnIndexOrThrow(_stmt, "carryoverCount")
        val _cursorIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _cursorIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<TaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_cursorIndexOfTitle)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_cursorIndexOfNotes)
          val _tmpPriority: TaskPriority
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfPriority)
          _tmpPriority = __converters.toTaskPriority(_tmp_1)
          val _tmpStatus: TaskStatus
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_cursorIndexOfStatus)
          _tmpStatus = __converters.toTaskStatus(_tmp_2)
          val _tmpScheduledDate: LocalDate
          val _tmp_3: String
          _tmp_3 = _stmt.getText(_cursorIndexOfScheduledDate)
          _tmpScheduledDate = __converters.toLocalDate(_tmp_3)
          val _tmpOriginalDate: LocalDate
          val _tmp_4: String
          _tmp_4 = _stmt.getText(_cursorIndexOfOriginalDate)
          _tmpOriginalDate = __converters.toLocalDate(_tmp_4)
          val _tmpCarryoverCount: Int
          _tmpCarryoverCount = _stmt.getLong(_cursorIndexOfCarryoverCount).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_cursorIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_cursorIndexOfUpdatedAt)
          _item =
              TaskEntity(_tmpId,_tmpTitle,_tmpNotes,_tmpPriority,_tmpStatus,_tmpScheduledDate,_tmpOriginalDate,_tmpCarryoverCount,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeUnverifiedPastTasks(today: LocalDate): Flow<List<TaskEntity>> {
    val _sql: String =
        "SELECT * FROM tasks WHERE scheduledDate < ? AND status = 'PENDING' ORDER BY scheduledDate ASC, createdAt ASC"
    return createFlow(__db, false, arrayOf("tasks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: String = __converters.fromLocalDate(today)
        _stmt.bindText(_argIndex, _tmp)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _cursorIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _cursorIndexOfScheduledDate: Int = getColumnIndexOrThrow(_stmt, "scheduledDate")
        val _cursorIndexOfOriginalDate: Int = getColumnIndexOrThrow(_stmt, "originalDate")
        val _cursorIndexOfCarryoverCount: Int = getColumnIndexOrThrow(_stmt, "carryoverCount")
        val _cursorIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _cursorIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<TaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_cursorIndexOfTitle)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_cursorIndexOfNotes)
          val _tmpPriority: TaskPriority
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfPriority)
          _tmpPriority = __converters.toTaskPriority(_tmp_1)
          val _tmpStatus: TaskStatus
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_cursorIndexOfStatus)
          _tmpStatus = __converters.toTaskStatus(_tmp_2)
          val _tmpScheduledDate: LocalDate
          val _tmp_3: String
          _tmp_3 = _stmt.getText(_cursorIndexOfScheduledDate)
          _tmpScheduledDate = __converters.toLocalDate(_tmp_3)
          val _tmpOriginalDate: LocalDate
          val _tmp_4: String
          _tmp_4 = _stmt.getText(_cursorIndexOfOriginalDate)
          _tmpOriginalDate = __converters.toLocalDate(_tmp_4)
          val _tmpCarryoverCount: Int
          _tmpCarryoverCount = _stmt.getLong(_cursorIndexOfCarryoverCount).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_cursorIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_cursorIndexOfUpdatedAt)
          _item =
              TaskEntity(_tmpId,_tmpTitle,_tmpNotes,_tmpPriority,_tmpStatus,_tmpScheduledDate,_tmpOriginalDate,_tmpCarryoverCount,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getUnverifiedPastTasks(today: LocalDate): List<TaskEntity> {
    val _sql: String =
        "SELECT * FROM tasks WHERE scheduledDate < ? AND status = 'PENDING' ORDER BY scheduledDate ASC, createdAt ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: String = __converters.fromLocalDate(today)
        _stmt.bindText(_argIndex, _tmp)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _cursorIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _cursorIndexOfScheduledDate: Int = getColumnIndexOrThrow(_stmt, "scheduledDate")
        val _cursorIndexOfOriginalDate: Int = getColumnIndexOrThrow(_stmt, "originalDate")
        val _cursorIndexOfCarryoverCount: Int = getColumnIndexOrThrow(_stmt, "carryoverCount")
        val _cursorIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _cursorIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<TaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_cursorIndexOfTitle)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_cursorIndexOfNotes)
          val _tmpPriority: TaskPriority
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfPriority)
          _tmpPriority = __converters.toTaskPriority(_tmp_1)
          val _tmpStatus: TaskStatus
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_cursorIndexOfStatus)
          _tmpStatus = __converters.toTaskStatus(_tmp_2)
          val _tmpScheduledDate: LocalDate
          val _tmp_3: String
          _tmp_3 = _stmt.getText(_cursorIndexOfScheduledDate)
          _tmpScheduledDate = __converters.toLocalDate(_tmp_3)
          val _tmpOriginalDate: LocalDate
          val _tmp_4: String
          _tmp_4 = _stmt.getText(_cursorIndexOfOriginalDate)
          _tmpOriginalDate = __converters.toLocalDate(_tmp_4)
          val _tmpCarryoverCount: Int
          _tmpCarryoverCount = _stmt.getLong(_cursorIndexOfCarryoverCount).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_cursorIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_cursorIndexOfUpdatedAt)
          _item =
              TaskEntity(_tmpId,_tmpTitle,_tmpNotes,_tmpPriority,_tmpStatus,_tmpScheduledDate,_tmpOriginalDate,_tmpCarryoverCount,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateTaskStatus(
    taskId: Long,
    status: TaskStatus,
    updatedAt: Long,
  ) {
    val _sql: String = "UPDATE tasks SET status = ?, updatedAt = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: String = __converters.fromTaskStatus(status)
        _stmt.bindText(_argIndex, _tmp)
        _argIndex = 2
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 3
        _stmt.bindLong(_argIndex, taskId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun carryOverTask(
    taskId: Long,
    tomorrow: LocalDate,
    updatedAt: Long,
  ) {
    val _sql: String =
        "UPDATE tasks SET status = 'CARRIED_FORWARD', scheduledDate = ?, carryoverCount = carryoverCount + 1, updatedAt = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: String = __converters.fromLocalDate(tomorrow)
        _stmt.bindText(_argIndex, _tmp)
        _argIndex = 2
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 3
        _stmt.bindLong(_argIndex, taskId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteTask(taskId: Long) {
    val _sql: String = "DELETE FROM tasks WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, taskId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
