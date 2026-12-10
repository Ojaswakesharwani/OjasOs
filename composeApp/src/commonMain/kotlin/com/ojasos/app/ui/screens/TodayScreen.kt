package com.ojasos.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ojasos.app.domain.copy.HinglishCopyDeck
import com.ojasos.app.domain.model.TaskItem
import com.ojasos.app.domain.model.TaskPriority
import com.ojasos.app.domain.model.TaskStatus
import com.ojasos.app.ui.components.CallerAvatar
import com.ojasos.app.ui.theme.OjasColors
import com.ojasos.app.ui.viewmodel.TodayUiState
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun TodayScreen(
    state: TodayUiState,
    onAddTask: (String, String, TaskPriority) -> Unit,
    onToggleTask: (TaskItem) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onTriggerCatchUpCall: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var newTitle by remember { mutableStateOf("") }
    var newNotes by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(TaskPriority.STANDARD) }
    var showComposerDetails by remember { mutableStateOf(false) }

    val now = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) }
    val greeting = when (now.hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }
    val formattedDate = remember(now) {
        val month = now.month.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
        val dayOfWeek = now.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
        "$dayOfWeek, ${now.dayOfMonth} $month"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OjasColors.CanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formattedDate.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = OjasColors.SecondaryInk
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$greeting, ${state.settings.userName}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OjasColors.PrimaryInk
                        )
                    }

                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(50),
                        color = OjasColors.ElevatedSurface,
                        border = BorderStroke(1.dp, OjasColors.HairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CallerAvatar(
                                customAvatarUri = state.settings.customAvatarUri,
                                contentDescription = state.settings.callerName,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = state.settings.callerName,
                                style = MaterialTheme.typography.labelMedium,
                                color = OjasColors.PrimaryInk
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = OjasColors.SecondarySurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(OjasColors.AccentPrimary)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${state.settings.callerName}’s EOD check-in window: ${state.settings.formattedWindow}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OjasColors.PrimaryInk
                        )
                    }
                }
            }

            if (state.missedLastNight) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = OjasColors.ElevatedSurface,
                        border = BorderStroke(1.5.dp, OjasColors.AccentPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = HinglishCopyDeck.missedBannerTitle(state.settings.userName),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OjasColors.AccentDanger
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = HinglishCopyDeck.missedBannerSubtitle(state.unverifiedPastTasks.size),
                                style = MaterialTheme.typography.bodyMedium,
                                color = OjasColors.SecondaryInk
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTriggerCatchUpCall()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = OjasColors.AccentPrimary),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneInTalk,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Review with ${state.settings.callerName} Now")
                            }
                        }
                    }
                }
            }

            if (state.carriedOverTasks.isNotEmpty()) {
                item {
                    SectionLabel("Carried Over from Yesterday (${state.carriedOverTasks.size})")
                }
                items(state.carriedOverTasks, key = { "carry_${it.id}" }) { task ->
                    TaskCard(
                        task = task,
                        onToggle = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleTask(task)
                        },
                        onDelete = { onDeleteTask(task.id) }
                    )
                }
            }

            item {
                SectionLabel("Active Today (${state.activeTasks.size})")
            }

            if (state.activeTasks.isEmpty() && state.carriedOverTasks.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = OjasColors.ElevatedSurface,
                        border = BorderStroke(1.dp, OjasColors.HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = HinglishCopyDeck.emptyState(state.settings.userName),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OjasColors.SecondaryInk,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(state.activeTasks, key = { "active_${it.id}" }) { task ->
                    TaskCard(
                        task = task,
                        onToggle = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleTask(task)
                        },
                        onDelete = { onDeleteTask(task.id) }
                    )
                }
            }

            if (state.completedTasks.isNotEmpty()) {
                item {
                    SectionLabel("Completed (${state.completedTasks.size})")
                }
                items(state.completedTasks, key = { "done_${it.id}" }) { task ->
                    TaskCard(
                        task = task,
                        onToggle = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleTask(task)
                        },
                        onDelete = { onDeleteTask(task.id) }
                    )
                }
            }
        }

        // Friction-free Bottom Task Composer
        Surface(
            color = OjasColors.ElevatedSurface,
            border = BorderStroke(1.dp, OjasColors.HairlineBorder),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                AnimatedVisibility(
                    visible = showComposerDetails,
                    enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)),
                    exit = fadeOut()
                ) {
                    Column(modifier = Modifier.padding(bottom = 8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TaskPriority.entries.forEach { priority ->
                                val selected = selectedPriority == priority
                                Surface(
                                    onClick = { selectedPriority = priority },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) OjasColors.AccentPrimary else OjasColors.SecondarySurface
                                ) {
                                    Text(
                                        text = priority.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else OjasColors.PrimaryInk,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newNotes,
                            onValueChange = { newNotes = it },
                            placeholder = { Text("Optional quick note…") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = OjasColors.HairlineBorder,
                                focusedBorderColor = OjasColors.AccentPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = {
                            newTitle = it
                            if (it.isNotEmpty()) showComposerDetails = true
                        },
                        placeholder = { Text("Add a task for today…") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = OjasColors.HairlineBorder,
                            focusedBorderColor = OjasColors.AccentPrimary,
                            unfocusedContainerColor = OjasColors.CanvasBackground,
                            focusedContainerColor = OjasColors.CanvasBackground
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        onClick = {
                            if (newTitle.isNotBlank()) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAddTask(newTitle, newNotes, selectedPriority)
                                newTitle = ""
                                newNotes = ""
                                selectedPriority = TaskPriority.STANDARD
                                showComposerDetails = false
                            }
                        },
                        shape = CircleShape,
                        color = if (newTitle.isNotBlank()) OjasColors.AccentPrimary else OjasColors.SecondarySurface,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add Task",
                                tint = if (newTitle.isNotBlank()) Color.White else OjasColors.SecondaryInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = OjasColors.SecondaryInk,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )
}

@Composable
private fun TaskCard(
    task: TaskItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val isDone = task.status == TaskStatus.COMPLETED
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = OjasColors.ElevatedSurface,
        border = BorderStroke(1.dp, OjasColors.HairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onToggle)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isDone) OjasColors.AccentSuccess else Color.Transparent)
                    .border(
                        width = 1.5.dp,
                        color = if (isDone) OjasColors.AccentSuccess else OjasColors.SecondaryInk,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isDone) OjasColors.SecondaryInk else OjasColors.PrimaryInk,
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (task.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = task.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OjasColors.SecondaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (task.priority == TaskPriority.FOCUS && !isDone) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OjasColors.AccentPrimary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Focus",
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 11.sp,
                        color = OjasColors.AccentPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    tint = OjasColors.SecondaryInk,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
