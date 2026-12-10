package com.ojasos.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ojasos.app.call.IncomingCallForegroundService

class CallAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val attempt = intent.getIntExtra(IncomingCallForegroundService.EXTRA_ATTEMPT_NUMBER, 1)
        val serviceIntent = Intent(context, IncomingCallForegroundService::class.java).apply {
            putExtra(IncomingCallForegroundService.EXTRA_ATTEMPT_NUMBER, attempt)
        }
        context.startForegroundService(serviceIntent)
    }
}
