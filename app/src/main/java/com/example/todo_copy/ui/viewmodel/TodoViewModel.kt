package com.example.todo_copy.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo_copy.data.local.entity.Task
import com.example.todo_copy.data.repository.TodoRepository
import com.example.todo_copy.domain.manager.TimerManager
import com.example.todo_copy.domain.model.TimerState
import com.example.todo_copy.domain.model.TimerStatus
import com.example.todo_copy.service.TimerService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoViewModel(
    private val repository: TodoRepository,
    private val timerManager: TimerManager,
    private val context: Context
) : ViewModel() {
    
    // StateFlow for tasks from repository
    val tasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    // StateFlow for timer state from TimerManager
    val timerState: StateFlow<TimerState?> = timerManager.timerState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    
    fun addTask(title: String, emoji: String = "📝") {
        viewModelScope.launch {
            val task = Task(
                title = title,
                emoji = emoji,
                timerDuration = 5,
                createdAt = System.currentTimeMillis()
            )
            repository.addTask(task)
        }
    }
    
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
    
    fun updateTaskDuration(task: Task, duration: Int) {
        viewModelScope.launch {
            val updatedTask = task.copy(timerDuration = duration)
            repository.updateTask(updatedTask)
        }
    }
    
    // Timer control functions
    fun startTimer(task: Task) {
        // Prevent multiple timers running simultaneously
        val currentTimerState = timerState.value
        if (currentTimerState != null && 
            (currentTimerState.status == TimerStatus.RUNNING || 
             currentTimerState.status == TimerStatus.PAUSED)) {
            // A timer is already active, don't start a new one
            return
        }
        
        // Start the foreground service
        val intent = Intent(context, TimerService::class.java).apply {
            action = TimerService.ACTION_START_TIMER
            putExtra(TimerService.EXTRA_TASK_ID, task.id)
            putExtra(TimerService.EXTRA_TASK_TITLE, task.title)
            putExtra(TimerService.EXTRA_DURATION_MINUTES, task.timerDuration)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }
    
    fun pauseTimer() {
        val intent = Intent(context, TimerService::class.java).apply {
            action = TimerService.ACTION_PAUSE_TIMER
        }
        context.startService(intent)
    }
    
    fun resumeTimer() {
        timerManager.resumeTimer()
    }
    
    fun stopTimer() {
        val intent = Intent(context, TimerService::class.java).apply {
            action = TimerService.ACTION_STOP_TIMER
        }
        context.startService(intent)
    }
}
