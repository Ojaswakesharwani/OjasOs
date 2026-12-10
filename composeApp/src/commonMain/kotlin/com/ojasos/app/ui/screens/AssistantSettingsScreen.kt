package com.ojasos.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ojasos.app.ui.components.CallerAvatar
import com.ojasos.app.ui.theme.OjasColors
import com.ojasos.app.ui.viewmodel.SettingsUiState
import kotlin.math.roundToInt

@Composable
fun AssistantSettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onUpdateCallerName: (String) -> Unit,
    onPickCustomAvatar: () -> Unit,
    onUpdateRetryInterval: (Int) -> Unit,
    onUpdateSpeechRate: (Float) -> Unit,
    onPreviewVoice: () -> Unit,
    onTestCallNow: () -> Unit,
    onRequestNotifications: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onOpenFullScreenIntentSettings: () -> Unit,
    onRequestBatteryExemption: () -> Unit
) {
    var callerNameDraft by remember(state.settings.callerName) {
        mutableStateOf(state.settings.callerName)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OjasColors.CanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = OjasColors.PrimaryInk
                )
            }
            Text(
                text = "Caller & Schedule",
                style = MaterialTheme.typography.titleLarge,
                color = OjasColors.PrimaryInk
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Caller Identity Card
            item {
                SettingsCard(title = "CALLER IDENTITY") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CallerAvatar(
                            customAvatarUri = state.settings.customAvatarUri,
                            contentDescription = state.settings.callerName,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = callerNameDraft,
                                onValueChange = {
                                    callerNameDraft = it
                                    onUpdateCallerName(it)
                                },
                                label = { Text("Caller Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onPickCustomAvatar,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Choose Custom Portrait")
                    }
                }
            }

            // Call Window & Retry Rules
            item {
                SettingsCard(title = "EOD CALL WINDOW & RETRIES") {
                    Text(
                        text = "Nightly Random Window: ${state.settings.formattedWindow}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = OjasColors.PrimaryInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Max 5 attempts per night so sleep is never disturbed late.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OjasColors.SecondaryInk
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Retry Gap",
                        style = MaterialTheme.typography.labelMedium,
                        color = OjasColors.SecondaryInk
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15).forEach { mins ->
                            val selected = state.settings.retryIntervalMinutes == mins
                            Surface(
                                onClick = { onUpdateRetryInterval(mins) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) OjasColors.AccentPrimary else OjasColors.SecondarySurface
                            ) {
                                Text(
                                    text = "$mins min",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else OjasColors.PrimaryInk,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Voice Tuning & Test Call
            item {
                SettingsCard(title = "HINGLISH VOICE & TEST") {
                    val rateFormatted = ((state.settings.voiceSpeechRate * 100).roundToInt() / 100.0)
                    Text(
                        text = "Speech Rate: ${rateFormatted}x",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OjasColors.PrimaryInk
                    )
                    Slider(
                        value = state.settings.voiceSpeechRate,
                        onValueChange = onUpdateSpeechRate,
                        valueRange = 0.85f..1.10f,
                        colors = SliderDefaults.colors(
                            thumbColor = OjasColors.AccentPrimary,
                            activeTrackColor = OjasColors.AccentPrimary
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onPreviewVoice,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Preview Voice")
                        }
                        Button(
                            onClick = onTestCallNow,
                            colors = ButtonDefaults.buttonColors(containerColor = OjasColors.AccentPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PhoneInTalk, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Call Now")
                        }
                    }
                }
            }

            // Permissions Health Check
            item {
                SettingsCard(title = "PERMISSIONS HEALTH CHECK") {
                    PermissionRow(
                        label = "Notifications (POST_NOTIFICATIONS)",
                        granted = state.permissionHealth.postNotificationsGranted,
                        onFix = onRequestNotifications
                    )
                    PermissionRow(
                        label = "Exact Alarms (SCHEDULE_EXACT_ALARM)",
                        granted = state.permissionHealth.exactAlarmGranted,
                        onFix = onOpenExactAlarmSettings
                    )
                    PermissionRow(
                        label = "Lock-Screen Call (USE_FULL_SCREEN_INTENT)",
                        granted = state.permissionHealth.fullScreenIntentGranted,
                        onFix = onOpenFullScreenIntentSettings
                    )
                    PermissionRow(
                        label = "Battery Optimization Exemption",
                        granted = state.permissionHealth.batteryOptimizationIgnored,
                        onFix = onRequestBatteryExemption
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = OjasColors.ElevatedSurface,
        border = BorderStroke(1.dp, OjasColors.HairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = OjasColors.SecondaryInk
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun PermissionRow(
    label: String,
    granted: Boolean,
    onFix: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = if (granted) OjasColors.AccentSuccess else OjasColors.AccentPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = OjasColors.PrimaryInk
            )
        }
        if (!granted) {
            OutlinedButton(
                onClick = onFix,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Enable", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
