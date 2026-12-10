package com.ojasos.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    state: TodayUiState,
    onAddTask: (String, String, TaskPriority) -> Unit,
    onToggleTask: (TaskItem) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onTriggerCatchUpCall: () -> Unit
) {
    val palette = OjasColors.palette
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val isCollapsed by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 80 }
    }

    var showNewTaskSheet by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newNotes by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(TaskPriority.STANDARD) }

    val now = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) }
    val formattedDate = remember(now) {
        val month = now.month.name.take(3)
        val dayOfWeek = now.dayOfWeek.name
        "$dayOfWeek, $month ${now.dayOfMonth}"
    }

    val activeCount = state.activeTasks.size + state.carriedOverTasks.size
    val doneCount = state.completedTasks.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.systemGroupedBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // iOS Top Navigation Bar (collapsing title + Pippo profile chip)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 16.dp)
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = isCollapsed,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.labelPrimary
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clip(RoundedCornerShape(50))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onOpenSettings
                    )
                    .padding(vertical = 4.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CallerAvatar(
                    customAvatarUri = state.settings.customAvatarUri,
                    contentDescription = state.settings.callerName,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = state.settings.callerName,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.systemBlue
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Large iOS Navigation Title
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.labelSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.labelPrimary
                    )
                }
            }

            // iOS 2x2 Summary Bento Grid (Apple Reminders Style)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RemindersBentoCard(
                        count = activeCount,
                        label = "Active",
                        badgeColor = palette.systemBlue,
                        icon = Icons.Rounded.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                    RemindersBentoCard(
                        count = doneCount,
                        label = "Done",
                        badgeColor = palette.systemGreen,
                        icon = Icons.Rounded.Check,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // iOS Live Activity / Night Call Status Pill
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.secondarySystemGroupedBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CallerAvatar(
                            customAvatarUri = state.settings.customAvatarUri,
                            contentDescription = state.settings.callerName,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${state.settings.callerName} • EOD Check-In",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.labelPrimary
                            )
                            Text(
                                text = state.settings.formattedWindow,
                                fontSize = 14.sp,
                                color = palette.labelSecondary
                            )
                        }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTriggerCatchUpCall()
                            },
                            shape = RoundedCornerShape(50),
                            color = palette.systemBlue.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "Test Call",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.systemBlue,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Missed Last-Night iOS Notification Banner
            if (state.missedLastNight) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.secondarySystemGroupedBackground,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(palette.systemRed.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = palette.systemRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = HinglishCopyDeck.missedBannerTitle(state.settings.userName),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.labelPrimary
                                )
                                Text(
                                    text = HinglishCopyDeck.missedBannerSubtitle(state.unverifiedPastTasks.size),
                                    fontSize = 13.sp,
                                    color = palette.labelSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTriggerCatchUpCall()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.systemBlue),
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("Review Now", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Carried Over Section (Inset Grouped)
            if (state.carriedOverTasks.isNotEmpty()) {
                item {
                    IosSectionHeader("CARRIED OVER FROM YESTERDAY")
                    IosInsetGroupedTaskList(
                        tasks = state.carriedOverTasks,
                        onToggleTask = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleTask(it)
                        },
                        onDeleteTask = onDeleteTask
                    )
                }
            }

            // Active Today Section (Inset Grouped)
            item {
                IosSectionHeader("TODAY")
                if (state.activeTasks.isEmpty() && state.carriedOverTasks.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.secondarySystemGroupedBackground,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = HinglishCopyDeck.emptyState(state.settings.userName),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.labelSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else if (state.activeTasks.isNotEmpty()) {
                    IosInsetGroupedTaskList(
                        tasks = state.activeTasks,
                        onToggleTask = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleTask(it)
                        },
                        onDeleteTask = onDeleteTask
                    )
                }
            }

            // Completed Section (Inset Grouped)
            if (state.completedTasks.isNotEmpty()) {
                item {
                    IosSectionHeader("COMPLETED")
                    IosInsetGroupedTaskList(
                        tasks = state.completedTasks,
                        onToggleTask = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleTask(it)
                        },
                        onDeleteTask = onDeleteTask
                    )
                }
            }
        }

        // iOS Sticky Translucent Bottom Add Bar
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 0.5.dp, color = palette.separatorHairline)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.secondarySystemGroupedBackground.copy(alpha = 0.88f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showNewTaskSheet = true
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(palette.systemBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "New Task",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "New Task",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.systemBlue
                    )
                }
            }
        }
    }

    // iOS ModalBottomSheet for Adding Task
    if (showNewTaskSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showNewTaskSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            containerColor = palette.secondarySystemGroupedBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cancel",
                        fontSize = 17.sp,
                        color = palette.systemBlue,
                        modifier = Modifier.clickable { showNewTaskSheet = false }
                    )
                    Text(
                        text = "New Task",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.labelPrimary
                    )
                    Text(
                        text = "Add",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (newTitle.isNotBlank()) palette.systemBlue else palette.labelTertiary,
                        modifier = Modifier.clickable(enabled = newTitle.isNotBlank()) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAddTask(newTitle, newNotes, selectedPriority)
                            newTitle = ""
                            newNotes = ""
                            selectedPriority = TaskPriority.STANDARD
                            showNewTaskSheet = false
                        }
                    )
                }

                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    placeholder = { Text("Title", color = palette.labelTertiary) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = palette.tertiarySystemGroupedBackground.copy(alpha = 0.5f),
                        focusedContainerColor = palette.tertiarySystemGroupedBackground.copy(alpha = 0.5f),
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = palette.systemBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = newNotes,
                    onValueChange = { newNotes = it },
                    placeholder = { Text("Notes", color = palette.labelTertiary) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = palette.tertiarySystemGroupedBackground.copy(alpha = 0.5f),
                        focusedContainerColor = palette.tertiarySystemGroupedBackground.copy(alpha = 0.5f),
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = palette.systemBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // iOS Segmented Control for Priority
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.tertiarySystemGroupedBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TaskPriority.entries.forEach { priority ->
                            val selected = selectedPriority == priority
                            Surface(
                                onClick = { selectedPriority = priority },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) palette.secondarySystemGroupedBackground else Color.Transparent,
                                shadowElevation = if (selected) 1.dp else 0.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = priority.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = palette.labelPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RemindersBentoCard(
    count: Int,
    label: String,
    badgeColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    val palette = OjasColors.palette
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.secondarySystemGroupedBackground,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = count.toString(),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                    color = palette.labelPrimary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.labelSecondary
            )
        }
    }
}

@Composable
private fun IosSectionHeader(title: String) {
    val palette = OjasColors.palette
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = palette.labelSecondary,
        modifier = Modifier.padding(horizontal = 32.dp, vertical = 6.dp)
    )
}

@Composable
private fun IosInsetGroupedTaskList(
    tasks: List<TaskItem>,
    onToggleTask: (TaskItem) -> Unit,
    onDeleteTask: (Long) -> Unit
) {
    val palette = OjasColors.palette
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.secondarySystemGroupedBackground,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column {
            tasks.forEachIndexed { index, task ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        if (value == SwipeToDismissBoxValue.EndToStart) {
                            onDeleteTask(task.id)
                            true
                        } else {
                            false
                        }
                    }
                )

                SwipeToDismissBox(
                    state = dismissState,
                    enableDismissFromStartToEnd = false,
                    backgroundContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(palette.systemRed)
                                .padding(horizontal = 20.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete",
                                tint = Color.White
                            )
                        }
                    }
                ) {
                    IosTaskRow(
                        task = task,
                        onToggle = { onToggleTask(task) }
                    )
                }

                if (index < tasks.lastIndex) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = palette.separatorHairline,
                        modifier = Modifier.padding(start = 52.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IosTaskRow(
    task: TaskItem,
    onToggle: () -> Unit
) {
    val palette = OjasColors.palette
    val isDone = task.status == TaskStatus.COMPLETED
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.secondarySystemGroupedBackground)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (isDone) palette.systemBlue else Color.Transparent)
                .border(
                    width = 1.5.dp,
                    color = if (isDone) palette.systemBlue else palette.checkboxBorder,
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
                color = if (isDone) palette.labelSecondary else palette.labelPrimary,
                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (task.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = task.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (task.priority == TaskPriority.FOCUS && !isDone) {
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.systemOrange.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "Focus",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.systemOrange,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}
