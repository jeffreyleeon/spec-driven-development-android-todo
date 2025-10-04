package com.example.todo_copy.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todo_copy.data.local.entity.Task
import com.example.todo_copy.domain.model.TimerState
import com.example.todo_copy.domain.model.TimerStatus
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun TaskItem(
    task: Task,
    onDelete: (Task) -> Unit,
    onTimerButtonClick: ((Task) -> Unit)? = null,
    timerState: TimerState? = null,
    onPlayPauseClick: (() -> Unit)? = null,
    onStartTimer: ((Task) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val swipeLeftThreshold = -200f
    val swipeRightThreshold = 200f
    
    // Check if this task has an active timer
    val isActiveTimer = timerState?.taskId == task.id && 
                       (timerState.status == TimerStatus.RUNNING || 
                        timerState.status == TimerStatus.PAUSED)
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Delete background (left swipe)
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    color = MaterialTheme.colorScheme.error,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        
        // Start timer background (right swipe)
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Start Timer",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        
        // Swipeable card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .then(
                    if (isActiveTimer) {
                        Modifier.border(
                            width = 3.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        Modifier
                    }
                )
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                when {
                                    offsetX.value < swipeLeftThreshold -> {
                                        // Swipe left - delete
                                        offsetX.animateTo(
                                            targetValue = -1000f,
                                            animationSpec = tween(durationMillis = 200)
                                        )
                                        onDelete(task)
                                    }
                                    offsetX.value > swipeRightThreshold -> {
                                        // Swipe right - start timer
                                        offsetX.animateTo(
                                            targetValue = 1000f,
                                            animationSpec = tween(durationMillis = 200)
                                        )
                                        onStartTimer?.invoke(task)
                                        // Reset position after starting timer
                                        offsetX.snapTo(0f)
                                    }
                                    else -> {
                                        // Reset position
                                        offsetX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = tween(durationMillis = 300)
                                        )
                                    }
                                }
                            }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                // Allow both left and right swipe
                                val newValue = offsetX.value + dragAmount
                                offsetX.snapTo(newValue)
                            }
                        }
                    )
                },
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Task title with emoji
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = task.emoji,
                        fontSize = 24.sp,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Text(
                        text = task.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                // Timer display or button
                if (isActiveTimer && timerState != null) {
                    // Show countdown and play/pause button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Countdown timer in MM:SS format
                        val minutes = (timerState.remainingMillis / 1000 / 60).toInt()
                        val seconds = (timerState.remainingMillis / 1000 % 60).toInt()
                        Text(
                            text = String.format("%02d:%02d", minutes, seconds),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        // Play/Pause button
                        Button(
                            onClick = { onPlayPauseClick?.invoke() },
                            modifier = Modifier.size(40.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Text(
                                text = if (timerState.status == TimerStatus.RUNNING) "⏸" else "▶",
                                fontSize = 16.sp
                            )
                        }
                    }
                } else {
                    // Timer button with duration
                    Button(
                        onClick = { onTimerButtonClick?.invoke(task) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${task.timerDuration} min",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
