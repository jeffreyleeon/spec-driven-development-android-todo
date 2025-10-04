package com.example.todo_copy.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todo_copy.data.local.entity.Task
import com.example.todo_copy.ui.components.TaskItem
import com.example.todo_copy.ui.components.TimerDurationPicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    tasks: List<Task>,
    onAddTask: (String, String) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onUpdateTaskDuration: (Task, Int) -> Unit,
    timerState: com.example.todo_copy.domain.model.TimerState? = null,
    onStartTimer: (Task) -> Unit = {},
    onPauseTimer: () -> Unit = {},
    onResumeTimer: () -> Unit = {},
    onStopTimer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var taskInput by remember { mutableStateOf("") }
    var selectedTaskId by remember { mutableStateOf<Long?>(null) }
    
    // Handle timer completion
    LaunchedEffect(timerState) {
        if (timerState?.status == com.example.todo_copy.domain.model.TimerStatus.COMPLETED) {
            // Timer completed - stop it
            onStopTimer()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "NowDoist",
                        style = TextStyle(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF6366F1),
                                    Color(0xFF8B5CF6),
                                    Color(0xFFEC4899)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(300f, 0f)
                            ),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            // Task input field at bottom
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = taskInput,
                        onValueChange = { taskInput = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Add a task") },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            if (taskInput.isNotBlank()) {
                                onAddTask(taskInput, "📝")
                                taskInput = ""
                            }
                        },
                        enabled = taskInput.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(56.dp)
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (tasks.isEmpty()) {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "📝",
                        fontSize = 64.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No tasks yet",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add a task to get started",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Task list
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        Column {
                            TaskItem(
                                task = task,
                                onDelete = onDeleteTask,
                                onTimerButtonClick = { clickedTask ->
                                    selectedTaskId = if (selectedTaskId == clickedTask.id) {
                                        null // Toggle off if already selected
                                    } else {
                                        clickedTask.id // Select this task
                                    }
                                },
                                timerState = timerState,
                                onPlayPauseClick = {
                                    // Toggle between pause and resume
                                    if (timerState?.status == com.example.todo_copy.domain.model.TimerStatus.RUNNING) {
                                        onPauseTimer()
                                    } else {
                                        onResumeTimer()
                                    }
                                },
                                onStartTimer = { taskToStart ->
                                    onStartTimer(taskToStart)
                                }
                            )
                            
                            // Show duration picker if this task is selected
                            if (selectedTaskId == task.id) {
                                TimerDurationPicker(
                                    selectedDuration = task.timerDuration,
                                    onDurationSelected = { duration ->
                                        onUpdateTaskDuration(task, duration)
                                        selectedTaskId = null
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
