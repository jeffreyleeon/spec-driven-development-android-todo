package com.example.todo_copy

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.todo_copy.data.local.TodoDatabase
import com.example.todo_copy.data.repository.TodoRepository
import com.example.todo_copy.domain.manager.TimerManager
import com.example.todo_copy.ui.screen.TodoScreen
import com.example.todo_copy.ui.theme.Todo_copyTheme
import com.example.todo_copy.ui.viewmodel.TodoViewModel

class MainActivity : ComponentActivity() {
    
    private lateinit var viewModel: TodoViewModel
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Permission result handled here
        // We can continue even if denied, but notifications won't show
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        // Initialize database, repository, timerManager, and viewModel
        val database = TodoDatabase.getDatabase(applicationContext)
        val repository = TodoRepository(database.todoDao())
        val timerManager = TimerManager.getInstance(applicationContext)
        viewModel = TodoViewModel(repository, timerManager, applicationContext)
        
        enableEdgeToEdge()
        setContent {
            Todo_copyTheme {
                // Collect tasks and timer state from ViewModel
                val tasks by viewModel.tasks.collectAsState()
                val timerState by viewModel.timerState.collectAsState()
                
                TodoScreen(
                    tasks = tasks,
                    onAddTask = { title, emoji ->
                        viewModel.addTask(title, emoji)
                    },
                    onDeleteTask = { task ->
                        viewModel.deleteTask(task)
                    },
                    onUpdateTaskDuration = { task, duration ->
                        viewModel.updateTaskDuration(task, duration)
                    },
                    timerState = timerState,
                    onStartTimer = { task ->
                        viewModel.startTimer(task)
                    },
                    onPauseTimer = {
                        viewModel.pauseTimer()
                    },
                    onResumeTimer = {
                        viewModel.resumeTimer()
                    },
                    onStopTimer = {
                        viewModel.stopTimer()
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}