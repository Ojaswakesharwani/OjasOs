package com.ojasos.app.`data`.local.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class OjasOsDatabase_Impl : OjasOsDatabase() {
  private val _taskDao: Lazy<TaskDao> = lazy {
    TaskDao_Impl(this)
  }


  private val _nightCallSessionDao: Lazy<NightCallSessionDao> = lazy {
    NightCallSessionDao_Impl(this)
  }


  private val _eodReportDao: Lazy<EodReportDao> = lazy {
    EodReportDao_Impl(this)
  }


  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "844adad6c0573488d4ade38e19add3ba", "a242e850c444f4afbca650614e270c6a") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `tasks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `notes` TEXT NOT NULL, `priority` TEXT NOT NULL, `status` TEXT NOT NULL, `scheduledDate` TEXT NOT NULL, `originalDate` TEXT NOT NULL, `carryoverCount` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `night_call_sessions` (`date` TEXT NOT NULL, `scheduledTimestampMillis` INTEGER NOT NULL, `attemptCount` INTEGER NOT NULL, `sessionStatus` TEXT NOT NULL, `lastAttemptMillis` INTEGER NOT NULL, PRIMARY KEY(`date`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `eod_reports` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `completedCount` INTEGER NOT NULL, `carriedForwardCount` INTEGER NOT NULL, `droppedCount` INTEGER NOT NULL, `callDurationSeconds` INTEGER NOT NULL, `summaryText` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '844adad6c0573488d4ade38e19add3ba')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `tasks`")
        connection.execSQL("DROP TABLE IF EXISTS `night_call_sessions`")
        connection.execSQL("DROP TABLE IF EXISTS `eod_reports`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsTasks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTasks.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("priority", TableInfo.Column("priority", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("status", TableInfo.Column("status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("scheduledDate", TableInfo.Column("scheduledDate", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("originalDate", TableInfo.Column("originalDate", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("carryoverCount", TableInfo.Column("carryoverCount", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTasks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTasks: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoTasks: TableInfo = TableInfo("tasks", _columnsTasks, _foreignKeysTasks,
            _indicesTasks)
        val _existingTasks: TableInfo = read(connection, "tasks")
        if (!_infoTasks.equals(_existingTasks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |tasks(com.ojasos.app.data.local.db.TaskEntity).
              | Expected:
              |""".trimMargin() + _infoTasks + """
              |
              | Found:
              |""".trimMargin() + _existingTasks)
        }
        val _columnsNightCallSessions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNightCallSessions.put("date", TableInfo.Column("date", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNightCallSessions.put("scheduledTimestampMillis",
            TableInfo.Column("scheduledTimestampMillis", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNightCallSessions.put("attemptCount", TableInfo.Column("attemptCount", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNightCallSessions.put("sessionStatus", TableInfo.Column("sessionStatus", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNightCallSessions.put("lastAttemptMillis", TableInfo.Column("lastAttemptMillis",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNightCallSessions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesNightCallSessions: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoNightCallSessions: TableInfo = TableInfo("night_call_sessions",
            _columnsNightCallSessions, _foreignKeysNightCallSessions, _indicesNightCallSessions)
        val _existingNightCallSessions: TableInfo = read(connection, "night_call_sessions")
        if (!_infoNightCallSessions.equals(_existingNightCallSessions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |night_call_sessions(com.ojasos.app.data.local.db.NightCallSessionEntity).
              | Expected:
              |""".trimMargin() + _infoNightCallSessions + """
              |
              | Found:
              |""".trimMargin() + _existingNightCallSessions)
        }
        val _columnsEodReports: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsEodReports.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEodReports.put("date", TableInfo.Column("date", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEodReports.put("completedCount", TableInfo.Column("completedCount", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEodReports.put("carriedForwardCount", TableInfo.Column("carriedForwardCount",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEodReports.put("droppedCount", TableInfo.Column("droppedCount", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEodReports.put("callDurationSeconds", TableInfo.Column("callDurationSeconds",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEodReports.put("summaryText", TableInfo.Column("summaryText", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysEodReports: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesEodReports: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoEodReports: TableInfo = TableInfo("eod_reports", _columnsEodReports,
            _foreignKeysEodReports, _indicesEodReports)
        val _existingEodReports: TableInfo = read(connection, "eod_reports")
        if (!_infoEodReports.equals(_existingEodReports)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |eod_reports(com.ojasos.app.data.local.db.EodReportEntity).
              | Expected:
              |""".trimMargin() + _infoEodReports + """
              |
              | Found:
              |""".trimMargin() + _existingEodReports)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "tasks", "night_call_sessions",
        "eod_reports")
  }

  public override fun clearAllTables() {
    super.performClear(false, "tasks", "night_call_sessions", "eod_reports")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(TaskDao::class, TaskDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(NightCallSessionDao::class,
        NightCallSessionDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(EodReportDao::class, EodReportDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun taskDao(): TaskDao = _taskDao.value

  public override fun nightCallSessionDao(): NightCallSessionDao = _nightCallSessionDao.value

  public override fun eodReportDao(): EodReportDao = _eodReportDao.value
}
