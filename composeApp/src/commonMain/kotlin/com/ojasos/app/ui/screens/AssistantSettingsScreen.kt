package com.ojasos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val palette = OjasColors.palette
    var callerNameDraft by remember(state.settings.callerName) {
        mutableStateOf(state.settings.callerName)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.systemGroupedBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // iOS Navigation Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onBack
                    )
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                    contentDescription = "Back",
                    tint = palette.systemBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Today",
                    fontSize = 17.sp,
                    color = palette.systemBlue
                )
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleMedium,
                color = palette.labelPrimary,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Top Centered Profile Hero (Apple ID Header Style)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CallerAvatar(
                        customAvatarUri = state.settings.customAvatarUri,
                        contentDescription = state.settings.callerName,
                        modifier = Modifier.size(88.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Edit Photo",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.systemBlue,
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onPickCustomAvatar
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.settings.callerName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.labelPrimary
                    )
                    Text(
                        text = "Personal EOD Assistant",
                        fontSize = 14.sp,
                        color = palette.labelSecondary
                    )
                }
            }

            // Section 1 — IDENTITY
            item {
                Column {
                    SettingsSectionHeader("IDENTITY")
                    IosInsetGroup {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Caller Name",
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.labelPrimary
                            )
                            BasicTextField(
                                value = callerNameDraft,
                                onValueChange = {
                                    callerNameDraft = it
                                    onUpdateCallerName(it)
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 17.sp,
                                    color = palette.systemBlue,
                                    textAlign = TextAlign.End
                                ),
                                cursorBrush = SolidColor(palette.systemBlue),
                                modifier = Modifier.width(160.dp)
                            )
                        }
                    }
                }
            }

            // Section 2 — CALL SCHEDULE
            item {
                Column {
                    SettingsSectionHeader("CALL SCHEDULE")
                    IosInsetGroup {
                        IosSettingsRow(
                            icon = Icons.Rounded.Schedule,
                            iconBg = palette.systemBlue,
                            title = "Call Window",
                            trailingContent = {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = palette.tertiarySystemGroupedBackground
                                ) {
                                    Text(
                                        text = state.settings.formattedWindow,
                                        fontSize = 14.sp,
                                        color = palette.labelPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        )
                        IosRowDivider()
                        IosSettingsRow(
                            icon = Icons.Rounded.Replay,
                            iconBg = palette.systemOrange,
                            title = "Retry Interval",
                            trailingContent = {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(5, 10, 15).forEach { mins ->
                                        val selected = state.settings.retryIntervalMinutes == mins
                                        Surface(
                                            onClick = { onUpdateRetryInterval(mins) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (selected) palette.systemBlue else palette.tertiarySystemGroupedBackground
                                        ) {
                                            Text(
                                                text = "${mins}m",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (selected) Color.White else palette.labelPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        )
                        IosRowDivider()
                        IosSettingsRow(
                            icon = Icons.Rounded.PhoneInTalk,
                            iconBg = palette.systemGreen,
                            title = "Night Retry Cap",
                            trailingContent = {
                                Text(
                                    text = "${state.settings.maxNightAttempts} calls",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.labelSecondary
                                )
                            }
                        )
                    }
                }
            }

            // Section 3 — VOICE & HINGLISH
            item {
                Column {
                    SettingsSectionHeader("VOICE & HINGLISH")
                    IosInsetGroup {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            val rateFormatted = ((state.settings.voiceSpeechRate * 100).roundToInt() / 100.0)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Voice Speed",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.labelPrimary
                                )
                                Text(
                                    text = "${rateFormatted}x",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                    color = palette.labelSecondary
                                )
                            }
                            Slider(
                                value = state.settings.voiceSpeechRate,
                                onValueChange = onUpdateSpeechRate,
                                valueRange = 0.85f..1.10f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = palette.systemBlue,
                                    inactiveTrackColor = palette.tertiarySystemGroupedBackground
                                )
                            )
                        }
                        IosRowDivider(startIndent = 16)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onPreviewVoice
                                )
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Preview ${state.settings.callerName}'s Voice",
                                fontSize = 17.sp,
                                color = palette.systemBlue
                            )
                        }
                        IosRowDivider(startIndent = 16)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onTestCallNow
                                )
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Test Call Now",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.systemBlue
                            )
                        }
                    }
                }
            }

            // Section 4 — ANDROID CALL PERMISSIONS
            item {
                Column {
                    SettingsSectionHeader("ANDROID CALL PERMISSIONS")
                    IosInsetGroup {
                        IosPermissionRow(
                            icon = Icons.Rounded.Notifications,
                            iconBg = palette.systemRed,
                            title = "Notifications",
                            granted = state.permissionHealth.postNotificationsGranted,
                            onFix = onRequestNotifications
                        )
                        IosRowDivider()
                        IosPermissionRow(
                            icon = Icons.Rounded.Alarm,
                            iconBg = palette.systemOrange,
                            title = "Exact Alarms",
                            granted = state.permissionHealth.exactAlarmGranted,
                            onFix = onOpenExactAlarmSettings
                        )
                        IosRowDivider()
                        IosPermissionRow(
                            icon = Icons.Rounded.PhoneInTalk,
                            iconBg = palette.systemBlue,
                            title = "Lock-Screen Full Intent",
                            granted = state.permissionHealth.fullScreenIntentGranted,
                            onFix = onOpenFullScreenIntentSettings
                        )
                        IosRowDivider()
                        IosPermissionRow(
                            icon = Icons.Rounded.BatteryChargingFull,
                            iconBg = palette.systemGreen,
                            title = "Battery Unrestricted",
                            granted = state.permissionHealth.batteryOptimizationIgnored,
                            onFix = onRequestBatteryExemption
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    val palette = OjasColors.palette
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = palette.labelSecondary,
        modifier = Modifier.padding(horizontal = 32.dp, vertical = 6.dp)
    )
}

@Composable
private fun IosInsetGroup(content: @Composable () -> Unit) {
    val palette = OjasColors.palette
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.secondarySystemGroupedBackground,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column { content() }
    }
}

@Composable
private fun IosRowDivider(startIndent: Int = 56) {
    val palette = OjasColors.palette
    HorizontalDivider(
        thickness = 0.5.dp,
        color = palette.separatorHairline,
        modifier = Modifier.padding(start = startIndent.dp)
    )
}

@Composable
private fun IosSettingsRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    trailingContent: @Composable () -> Unit
) {
    val palette = OjasColors.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.labelPrimary,
            modifier = Modifier.weight(1f)
        )
        trailingContent()
    }
}

@Composable
private fun IosPermissionRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    granted: Boolean,
    onFix: () -> Unit
) {
    val palette = OjasColors.palette
    IosSettingsRow(
        icon = icon,
        iconBg = iconBg,
        title = title,
        trailingContent = {
            if (granted) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Granted",
                    tint = palette.systemGreen,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Surface(
                    onClick = onFix,
                    shape = RoundedCornerShape(50),
                    color = palette.systemRed
                ) {
                    Text(
                        text = "Fix",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    )
}
