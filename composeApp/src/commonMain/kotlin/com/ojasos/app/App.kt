package com.ojasos.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.ojasos.app.ui.screens.AssistantSettingsScreen
import com.ojasos.app.ui.screens.TodayScreen
import com.ojasos.app.ui.theme.OjasOsTheme
import com.ojasos.app.ui.viewmodel.SettingsViewModel
import com.ojasos.app.ui.viewmodel.TodayViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OjasOsApp(
    onPickCustomAvatar: ((String?) -> Unit) -> Unit = {}
) {
    OjasOsTheme {
        var showSettings by remember { mutableStateOf(false) }

        if (showSettings) {
            val settingsViewModel: SettingsViewModel = koinViewModel()
            val settingsState by settingsViewModel.uiState.collectAsState()
            AssistantSettingsScreen(
                state = settingsState,
                onBack = { showSettings = false },
                onUpdateCallerName = settingsViewModel::updateCallerName,
                onPickCustomAvatar = {
                    onPickCustomAvatar { uri ->
                        settingsViewModel.updateCustomAvatarUri(uri)
                    }
                },
                onUpdateRetryInterval = settingsViewModel::updateRetryInterval,
                onUpdateSpeechRate = settingsViewModel::updateVoiceSpeechRate,
                onPreviewVoice = settingsViewModel::previewVoice,
                onTestCallNow = settingsViewModel::triggerTestCallNow,
                onRequestNotifications = settingsViewModel::requestNotifications,
                onOpenExactAlarmSettings = settingsViewModel::openExactAlarmSettings,
                onOpenFullScreenIntentSettings = settingsViewModel::openFullScreenIntentSettings,
                onRequestBatteryExemption = settingsViewModel::requestBatteryExemption
            )
        } else {
            val todayViewModel: TodayViewModel = koinViewModel()
            val todayState by todayViewModel.uiState.collectAsState()
            TodayScreen(
                state = todayState,
                onAddTask = todayViewModel::addTask,
                onToggleTask = todayViewModel::toggleTaskCompletion,
                onDeleteTask = todayViewModel::deleteTask,
                onOpenSettings = { showSettings = true },
                onTriggerCatchUpCall = todayViewModel::triggerCatchUpCallNow
            )
        }
    }
}
