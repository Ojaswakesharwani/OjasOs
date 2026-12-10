package com.ojasos.app.`data`.local.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.ojasos.app.domain.model.NightSessionStatus
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class NightCallSessionDao_Impl(
  __db: RoomDatabase,
) : NightCallSessionDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfNightCallSessionEntity: EntityInsertAdapter<NightCallSessionEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__insertAdapterOfNightCallSessionEntity = object :
        EntityInsertAdapter<NightCallSessionEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `night_call_sessions` (`date`,`scheduledTimestampMillis`,`attemptCount`,`sessionStatus`,`lastAttemptMillis`) VALUES (?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: NightCallSessionEntity) {
        val _tmp: String = __converters.fromLocalDate(entity.date)
        statement.bindText(1, _tmp)
        statement.bindLong(2, entity.scheduledTimestampMillis)
        statement.bindLong(3, entity.attemptCount.toLong())
        val _tmp_1: String = __converters.fromNightSessionStatus(entity.sessionStatus)
        statement.bindText(4, _tmp_1)
        statement.bindLong(5, entity.lastAttemptMillis)
      }
    }
  }

  public override suspend fun upsertSession(session: NightCallSessionEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfNightCallSessionEntity.insert(_connection, session)
  }

  public override fun observeSessionForDate(date: LocalDate): Flow<NightCallSessionEntity?> {
    val _sql: String = "SELECT * FROM night_call_sessions WHERE date = ? LIMIT 1"
    return createFlow(__db, false, arrayOf("night_call_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: String = __converters.fromLocalDate(date)
        _stmt.bindText(_argIndex, _tmp)
        val _cursorIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _cursorIndexOfScheduledTimestampMillis: Int = getColumnIndexOrThrow(_stmt,
            "scheduledTimestampMillis")
        val _cursorIndexOfAttemptCount: Int = getColumnIndexOrThrow(_stmt, "attemptCount")
        val _cursorIndexOfSessionStatus: Int = getColumnIndexOrThrow(_stmt, "sessionStatus")
        val _cursorIndexOfLastAttemptMillis: Int = getColumnIndexOrThrow(_stmt, "lastAttemptMillis")
        val _result: NightCallSessionEntity?
        if (_stmt.step()) {
          val _tmpDate: LocalDate
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfDate)
          _tmpDate = __converters.toLocalDate(_tmp_1)
          val _tmpScheduledTimestampMillis: Long
          _tmpScheduledTimestampMillis = _stmt.getLong(_cursorIndexOfScheduledTimestampMillis)
          val _tmpAttemptCount: Int
          _tmpAttemptCount = _stmt.getLong(_cursorIndexOfAttemptCount).toInt()
          val _tmpSessionStatus: NightSessionStatus
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_cursorIndexOfSessionStatus)
          _tmpSessionStatus = __converters.toNightSessionStatus(_tmp_2)
          val _tmpLastAttemptMillis: Long
          _tmpLastAttemptMillis = _stmt.getLong(_cursorIndexOfLastAttemptMillis)
          _result =
              NightCallSessionEntity(_tmpDate,_tmpScheduledTimestampMillis,_tmpAttemptCount,_tmpSessionStatus,_tmpLastAttemptMillis)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSessionForDate(date: LocalDate): NightCallSessionEntity? {
    val _sql: String = "SELECT * FROM night_call_sessions WHERE date = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: String = __converters.fromLocalDate(date)
        _stmt.bindText(_argIndex, _tmp)
        val _cursorIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _cursorIndexOfScheduledTimestampMillis: Int = getColumnIndexOrThrow(_stmt,
            "scheduledTimestampMillis")
        val _cursorIndexOfAttemptCount: Int = getColumnIndexOrThrow(_stmt, "attemptCount")
        val _cursorIndexOfSessionStatus: Int = getColumnIndexOrThrow(_stmt, "sessionStatus")
        val _cursorIndexOfLastAttemptMillis: Int = getColumnIndexOrThrow(_stmt, "lastAttemptMillis")
        val _result: NightCallSessionEntity?
        if (_stmt.step()) {
          val _tmpDate: LocalDate
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfDate)
          _tmpDate = __converters.toLocalDate(_tmp_1)
          val _tmpScheduledTimestampMillis: Long
          _tmpScheduledTimestampMillis = _stmt.getLong(_cursorIndexOfScheduledTimestampMillis)
          val _tmpAttemptCount: Int
          _tmpAttemptCount = _stmt.getLong(_cursorIndexOfAttemptCount).toInt()
          val _tmpSessionStatus: NightSessionStatus
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_cursorIndexOfSessionStatus)
          _tmpSessionStatus = __converters.toNightSessionStatus(_tmp_2)
          val _tmpLastAttemptMillis: Long
          _tmpLastAttemptMillis = _stmt.getLong(_cursorIndexOfLastAttemptMillis)
          _result =
              NightCallSessionEntity(_tmpDate,_tmpScheduledTimestampMillis,_tmpAttemptCount,_tmpSessionStatus,_tmpLastAttemptMillis)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
