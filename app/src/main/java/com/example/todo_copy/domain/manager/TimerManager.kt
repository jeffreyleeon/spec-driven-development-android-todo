package com.example.todo_copy.domain.manager

import android.content.Context
import android.content.SharedPreferences
import com.example.todo_copy.domain.model.TimerState
import com.example.todo_copy.domain.model.TimerStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TimerManager private constructor(private val context: Context) {
    private val _timerState = MutableStateFlow<TimerState?>(null)
    val timerState: StateFlow<TimerState?> = _timerState.asStateFlow()
    
    private val timerScope = CoroutineScope(Dispatchers.Default)
    private var timerJob: Job? = null
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "timer_prefs",
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val KEY_TASK_ID = "task_id"
        private const val KEY_START_TIME = "start_time"
        private const val KEY_DURATION_MILLIS = "duration_millis"
        private const val KEY_REMAINING_MILLIS = "remaining_millis"
        private const val KEY_STATUS = "status"
        private const val KEY_HAS_ACTIVE_TIMER = "has_active_timer"
        
        @Volatile
        private var INSTANCE: TimerManager? = null
        
        fun getInstance(context: Context): TimerManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: TimerManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    init {
        // Restore timer state on initialization
        restoreTimerState()
    }
    
    fun startTimer(taskId: Long, durationMinutes: Int) {
        // Cancel any existing timer
        stopTimer()
        
        val durationMillis = durationMinutes * 60 * 1000L
        val startTime = System.currentTimeMillis()
        
        val newState = TimerState(
            taskId = taskId,
            startTime = startTime,
            durationMillis = durationMillis,
            remainingMillis = durationMillis,
            status = TimerStatus.RUNNING
        )
        
        _timerState.value = newState
        saveTimerState(newState)
        startCountdown()
    }
    
    fun pauseTimer() {
        val currentState = _timerState.value
        if (currentState != null && currentState.status == TimerStatus.RUNNING) {
            timerJob?.cancel()
            val pausedState = currentState.copy(status = TimerStatus.PAUSED)
            _timerState.value = pausedState
            saveTimerState(pausedState)
        }
    }
    
    fun resumeTimer() {
        val currentState = _timerState.value
        if (currentState != null && currentState.status == TimerStatus.PAUSED) {
            // Adjust start time to account for pause duration
            val pausedDuration = System.currentTimeMillis() - currentState.startTime - 
                                (currentState.durationMillis - currentState.remainingMillis)
            val newStartTime = System.currentTimeMillis() - (currentState.durationMillis - currentState.remainingMillis)
            
            val resumedState = currentState.copy(
                status = TimerStatus.RUNNING,
                startTime = newStartTime
            )
            _timerState.value = resumedState
            saveTimerState(resumedState)
            startCountdown()
        }
    }
    
    fun stopTimer() {
        timerJob?.cancel()
        _timerState.value = null
        clearTimerState()
    }
    
    fun getTimerState(): TimerState? {
        return _timerState.value
    }
    
    private fun startCountdown() {
        timerJob = timerScope.launch {
            while (true) {
                val currentState = _timerState.value
                if (currentState == null || currentState.status != TimerStatus.RUNNING) {
                    break
                }
                
                delay(1000) // Update every second
                
                val elapsed = System.currentTimeMillis() - currentState.startTime
                val remaining = (currentState.durationMillis - elapsed).coerceAtLeast(0)
                
                if (remaining <= 0) {
                    // Timer completed
                    val completedState = currentState.copy(
                        remainingMillis = 0,
                        status = TimerStatus.COMPLETED
                    )
                    _timerState.value = completedState
                    clearTimerState()
                    break
                } else {
                    // Update remaining time
                    val updatedState = currentState.copy(
                        remainingMillis = remaining
                    )
                    _timerState.value = updatedState
                    saveTimerState(updatedState)
                }
            }
        }
    }
    
    private fun saveTimerState(state: TimerState) {
        prefs.edit().apply {
            putBoolean(KEY_HAS_ACTIVE_TIMER, true)
            putLong(KEY_TASK_ID, state.taskId)
            putLong(KEY_START_TIME, state.startTime)
            putLong(KEY_DURATION_MILLIS, state.durationMillis)
            putLong(KEY_REMAINING_MILLIS, state.remainingMillis)
            putString(KEY_STATUS, state.status.name)
            apply()
        }
    }
    
    private fun restoreTimerState() {
        if (!prefs.getBoolean(KEY_HAS_ACTIVE_TIMER, false)) {
            return
        }
        
        try {
            val taskId = prefs.getLong(KEY_TASK_ID, -1)
            val startTime = prefs.getLong(KEY_START_TIME, 0)
            val durationMillis = prefs.getLong(KEY_DURATION_MILLIS, 0)
            val remainingMillis = prefs.getLong(KEY_REMAINING_MILLIS, 0)
            val statusString = prefs.getString(KEY_STATUS, TimerStatus.IDLE.name) ?: TimerStatus.IDLE.name
            val status = TimerStatus.valueOf(statusString)
            
            if (taskId != -1L && durationMillis > 0) {
                // Calculate actual remaining time based on elapsed time
                val elapsed = System.currentTimeMillis() - startTime
                val actualRemaining = (durationMillis - elapsed).coerceAtLeast(0)
                
                if (actualRemaining > 0 && status == TimerStatus.RUNNING) {
                    // Timer is still valid, restore it
                    val restoredState = TimerState(
                        taskId = taskId,
                        startTime = startTime,
                        durationMillis = durationMillis,
                        remainingMillis = actualRemaining,
                        status = status
                    )
                    _timerState.value = restoredState
                    startCountdown()
                } else if (status == TimerStatus.PAUSED) {
                    // Restore paused timer
                    val restoredState = TimerState(
                        taskId = taskId,
                        startTime = startTime,
                        durationMillis = durationMillis,
                        remainingMillis = remainingMillis,
                        status = status
                    )
                    _timerState.value = restoredState
                } else {
                    // Timer expired, clear it
                    clearTimerState()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            clearTimerState()
        }
    }
    
    private fun clearTimerState() {
        prefs.edit().clear().apply()
    }
}
