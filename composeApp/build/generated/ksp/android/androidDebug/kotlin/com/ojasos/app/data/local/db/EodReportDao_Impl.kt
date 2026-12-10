package com.ojasos.app.`data`.local.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class EodReportDao_Impl(
  __db: RoomDatabase,
) : EodReportDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfEodReportEntity: EntityInsertAdapter<EodReportEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__insertAdapterOfEodReportEntity = object : EntityInsertAdapter<EodReportEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `eod_reports` (`id`,`date`,`completedCount`,`carriedForwardCount`,`droppedCount`,`callDurationSeconds`,`summaryText`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: EodReportEntity) {
        statement.bindLong(1, entity.id)
        val _tmp: String = __converters.fromLocalDate(entity.date)
        statement.bindText(2, _tmp)
        statement.bindLong(3, entity.completedCount.toLong())
        statement.bindLong(4, entity.carriedForwardCount.toLong())
        statement.bindLong(5, entity.droppedCount.toLong())
        statement.bindLong(6, entity.callDurationSeconds.toLong())
        statement.bindText(7, entity.summaryText)
      }
    }
  }

  public override suspend fun insertReport(report: EodReportEntity): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfEodReportEntity.insertAndReturnId(_connection, report)
    _result
  }

  public override fun observeAllReports(): Flow<List<EodReportEntity>> {
    val _sql: String = "SELECT * FROM eod_reports ORDER BY date DESC"
    return createFlow(__db, false, arrayOf("eod_reports")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _cursorIndexOfCompletedCount: Int = getColumnIndexOrThrow(_stmt, "completedCount")
        val _cursorIndexOfCarriedForwardCount: Int = getColumnIndexOrThrow(_stmt,
            "carriedForwardCount")
        val _cursorIndexOfDroppedCount: Int = getColumnIndexOrThrow(_stmt, "droppedCount")
        val _cursorIndexOfCallDurationSeconds: Int = getColumnIndexOrThrow(_stmt,
            "callDurationSeconds")
        val _cursorIndexOfSummaryText: Int = getColumnIndexOrThrow(_stmt, "summaryText")
        val _result: MutableList<EodReportEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: EodReportEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpDate: LocalDate
          val _tmp: String
          _tmp = _stmt.getText(_cursorIndexOfDate)
          _tmpDate = __converters.toLocalDate(_tmp)
          val _tmpCompletedCount: Int
          _tmpCompletedCount = _stmt.getLong(_cursorIndexOfCompletedCount).toInt()
          val _tmpCarriedForwardCount: Int
          _tmpCarriedForwardCount = _stmt.getLong(_cursorIndexOfCarriedForwardCount).toInt()
          val _tmpDroppedCount: Int
          _tmpDroppedCount = _stmt.getLong(_cursorIndexOfDroppedCount).toInt()
          val _tmpCallDurationSeconds: Int
          _tmpCallDurationSeconds = _stmt.getLong(_cursorIndexOfCallDurationSeconds).toInt()
          val _tmpSummaryText: String
          _tmpSummaryText = _stmt.getText(_cursorIndexOfSummaryText)
          _item =
              EodReportEntity(_tmpId,_tmpDate,_tmpCompletedCount,_tmpCarriedForwardCount,_tmpDroppedCount,_tmpCallDurationSeconds,_tmpSummaryText)
          _result.add(_item)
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
