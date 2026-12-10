package com.ojasos.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ojasos.app.data.local.prefs.SettingsStore
import com.ojasos.app.platform.CallScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val koin = GlobalContext.getOrNull() ?: return@launch
                val settingsStore = koin.get<SettingsStore>()
                val scheduler = koin.get<CallScheduler>()
                scheduler.scheduleTonightRandomCall(settingsStore.getSettings())
            } finally {
                pendingResult.finish()
            }
        }
    }
}
