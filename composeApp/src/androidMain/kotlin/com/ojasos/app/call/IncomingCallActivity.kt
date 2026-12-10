package com.ojasos.app.call

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.ojasos.app.data.local.prefs.SettingsStore
import com.ojasos.app.data.repository.CallSessionRepository
import com.ojasos.app.domain.copy.HinglishCopyDeck
import com.ojasos.app.domain.model.AssistantSettings
import com.ojasos.app.domain.model.NightSessionStatus
import com.ojasos.app.platform.CallScheduler
import com.ojasos.app.ui.components.CallerAvatar
import com.ojasos.app.ui.components.rememberCustomAvatarPainter
import com.ojasos.app.ui.screens.ActiveCallScreen
import com.ojasos.app.ui.theme.OjasColors
import com.ojasos.app.ui.theme.OjasOsTheme
import com.ojasos.app.ui.viewmodel.ActiveCallViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import ojasos.composeapp.generated.resources.Res
import ojasos.composeapp.generated.resources.pippo_avatar
import org.jetbrains.compose.resources.painterResource
import org.koin.android.ext.android.inject
import org.koin.compose.viewmodel.koinViewModel

class IncomingCallActivity : ComponentActivity() {

    private val settingsStore: SettingsStore by inject()
    private val callScheduler: CallScheduler by inject()
    private val callSessionRepository: CallSessionRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val attemptNumber = intent.getIntExtra(IncomingCallForegroundService.EXTRA_ATTEMPT_NUMBER, 1)
        val isTestCall = intent.getBooleanExtra(IncomingCallForegroundService.EXTRA_IS_TEST_CALL, false)

        setContent {
            OjasOsTheme {
                val settings by settingsStore.settingsFlow.collectAsState(initial = AssistantSettings())
                var isAnswered by remember { mutableStateOf(false) }

                if (isAnswered) {
                    val activeCallViewModel: ActiveCallViewModel = koinViewModel()
                    val callState by activeCallViewModel.uiState.collectAsState()

                    LaunchedEffect(callState.callEnded) {
                        if (callState.callEnded) {
                            finishAndRemoveTask()
                        }
                    }

                    ActiveCallScreen(
                        state = callState,
                        onMarkDone = activeCallViewModel::onMarkDone,
                        onCarryForward = activeCallViewModel::onCarryForward,
                        onDropTask = activeCallViewModel::onDropTask,
                        onToggleSpeaker = activeCallViewModel::toggleSpeaker,
                        onToggleMute = activeCallViewModel::toggleMute,
                        onEndCall = activeCallViewModel::endCallManually
                    )
                } else {
                    IncomingCallPosterScreen(
                        settings = settings,
                        attemptNumber = attemptNumber,
                        onAnswer = {
                            stopRingingService()
                            isAnswered = true
                        },
                        onDecline = {
                            stopRingingService()
                            if (!isTestCall) {
                                handleDeclinedCall(attemptNumber, settings)
                            }
                            finishAndRemoveTask()
                        }
                    )
                }
            }
        }
    }

    private fun stopRingingService() {
        val stopIntent = Intent(this, IncomingCallForegroundService::class.java).apply {
            action = IncomingCallForegroundService.ACTION_STOP_RINGING
        }
        startService(stopIntent)
    }

    private fun handleDeclinedCall(attemptNumber: Int, settings: AssistantSettings) {
        CoroutineScope(Dispatchers.IO).launch {
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            if (attemptNumber < settings.maxNightAttempts) {
                callSessionRepository.recordAttempt(today, attemptNumber, NightSessionStatus.SCHEDULED)
                callScheduler.scheduleRetryCall(attemptNumber + 1, settings)
            } else {
                callSessionRepository.recordAttempt(today, attemptNumber, NightSessionStatus.MISSED_MAX_ATTEMPTS)
            }
        }
    }
}

@Composable
private fun IncomingCallPosterScreen(
    settings: AssistantSettings,
    attemptNumber: Int,
    onAnswer: () -> Unit,
    onDecline: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val pulseTransition = rememberInfiniteTransition(label = "ring_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val customPainter = rememberCustomAvatarPainter(settings.customAvatarUri)
    val posterPainter = customPainter ?: painterResource(Res.drawable.pippo_avatar)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OjasColors.CallCanvasDeep)
    ) {
        // Full-bleed darkened editorial portrait (iOS Contact Poster aesthetic)
        Image(
            painter = posterPainter,
            contentDescription = settings.callerName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.45f),
                            Color.Black.copy(alpha = 0.25f),
                            OjasColors.CallCanvasDeep.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Half: Status Pill + Caller Name + Subtle Portrait Ring
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    Text(
                        text = if (attemptNumber > 1) "RETRY $attemptNumber OF ${settings.maxNightAttempts}" else "EOD CHECK-IN",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = settings.callerName,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )

                if (attemptNumber > 1) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = HinglishCopyDeck.retrySubtitle(attemptNumber, settings.maxNightAttempts, settings.userName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                CallerAvatar(
                    customAvatarUri = settings.customAvatarUri,
                    contentDescription = settings.callerName,
                    borderColor = Color.White.copy(alpha = 0.35f),
                    borderWidth = 2.dp,
                    modifier = Modifier
                        .size(116.dp)
                        .scale(pulseScale)
                )
            }

            // Bottom Half: Samsung One UI Ergonomic Thumb Zone
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDecline()
                        },
                        shape = CircleShape,
                        color = OjasColors.AccentDanger,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CallEnd,
                                contentDescription = "Decline",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Decline",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAnswer()
                        },
                        shape = CircleShape,
                        color = OjasColors.AccentSuccess,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Answer",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Answer",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}
