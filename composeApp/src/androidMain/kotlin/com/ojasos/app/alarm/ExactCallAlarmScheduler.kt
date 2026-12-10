package com.ojasos.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.ojasos.app.call.IncomingCallForegroundService
import com.ojasos.app.domain.model.AssistantSettings
import com.ojasos.app.platform.CallScheduler
import java.util.Calendar
import kotlin.random.Random

class ExactCallAlarmScheduler(
    private val context: Context
) : CallScheduler {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun scheduleTonightRandomCall(settings: AssistantSettings) {
        val now = Calendar.getInstance()
        val startCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, settings.callWindowStartHour)
            set(Calendar.MINUTE, settings.callWindowStartMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, settings.callWindowEndHour)
            set(Calendar.MINUTE, settings.callWindowEndMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (endCal.timeInMillis <= now.timeInMillis) {
            startCal.add(Calendar.DAY_OF_YEAR, 1)
            endCal.add(Calendar.DAY_OF_YEAR, 1)
        }

        val effectiveStart = maxOf(startCal.timeInMillis, now.timeInMillis + 60_000L)
        val range = (endCal.timeInMillis - effectiveStart).coerceAtLeast(1L)
        val triggerAtMillis = effectiveStart + Random.nextLong(range)

        scheduleExact(triggerAtMillis, attemptNumber = 1)
    }

    override fun scheduleRetryCall(attemptNumber: Int, settings: AssistantSettings) {
        if (attemptNumber > settings.maxNightAttempts) return
        val triggerAtMillis = System.currentTimeMillis() + settings.retryIntervalMinutes * 60_000L
        scheduleExact(triggerAtMillis, attemptNumber = attemptNumber)
    }

    override fun cancelAllPendingCalls() {
        val intent = Intent(context, CallAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_CALL,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pending)
    }

    override fun triggerTestCallNow() {
        val serviceIntent = Intent(context, IncomingCallForegroundService::class.java).apply {
            putExtra(IncomingCallForegroundService.EXTRA_ATTEMPT_NUMBER, 1)
            putExtra(IncomingCallForegroundService.EXTRA_IS_TEST_CALL, true)
        }
        context.startForegroundService(serviceIntent)
    }

    private fun scheduleExact(triggerAtMillis: Long, attemptNumber: Int) {
        val intent = Intent(context, CallAlarmReceiver::class.java).apply {
            putExtra(IncomingCallForegroundService.EXTRA_ATTEMPT_NUMBER, attemptNumber)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_CALL,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        }
    }

    companion object {
        private const val REQUEST_CODE_CALL = 2130
    }
}
