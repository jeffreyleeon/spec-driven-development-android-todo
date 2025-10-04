package com.example.todo_copy.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.example.todo_copy.MainActivity
import com.example.todo_copy.domain.manager.TimerManager
import com.example.todo_copy.domain.model.TimerStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TimerService : Service() {

    private lateinit var notificationManager: NotificationManager
    private lateinit var timerManager: TimerManager
    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var currentTaskTitle: String = "Task"

    companion object {
        const val CHANNEL_ID = "timer_channel"
        const val COMPLETION_CHANNEL_ID = "timer_completion_channel"
        const val NOTIFICATION_ID = 1
        const val COMPLETION_NOTIFICATION_ID = 2
        const val ACTION_START_TIMER = "ACTION_START_TIMER"
        const val ACTION_PAUSE_TIMER = "ACTION_PAUSE_TIMER"
        const val ACTION_STOP_TIMER = "ACTION_STOP_TIMER"
        const val EXTRA_TASK_ID = "EXTRA_TASK_ID"
        const val EXTRA_TASK_TITLE = "EXTRA_TASK_TITLE"
        const val EXTRA_DURATION_MINUTES = "EXTRA_DURATION_MINUTES"
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        timerManager = TimerManager.getInstance(applicationContext)
        createNotificationChannel()
        observeTimerState()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_TIMER -> {
                val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1)
                currentTaskTitle = intent.getStringExtra(EXTRA_TASK_TITLE) ?: "Task"
                val durationMinutes = intent.getIntExtra(EXTRA_DURATION_MINUTES, 5)
                
                timerManager.startTimer(taskId, durationMinutes)
                startForeground(NOTIFICATION_ID, createNotification(currentTaskTitle, durationMinutes * 60))
            }
            ACTION_PAUSE_TIMER -> {
                timerManager.pauseTimer()
            }
            ACTION_STOP_TIMER -> {
                timerManager.stopTimer()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun observeTimerState() {
        serviceScope.launch {
            timerManager.timerState.collectLatest { state ->
                when {
                    state == null -> {
                        // Timer stopped
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                    state.status == TimerStatus.COMPLETED -> {
                        // Timer completed
                        handleTimerCompletion()
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                    state.status == TimerStatus.RUNNING || state.status == TimerStatus.PAUSED -> {
                        // Update notification with remaining time
                        val remainingSeconds = (state.remainingMillis / 1000).toInt()
                        updateNotification(currentTaskTitle, remainingSeconds)
                    }
                }
            }
        }
    }

    private fun handleTimerCompletion() {
        // Show completion notification
        showCompletionNotification()
        
        // Play sound and vibrate
        playCompletionSound()
        vibrateDevice()
    }

    private fun showCompletionNotification() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, COMPLETION_CHANNEL_ID)
            .setContentTitle("Timer Complete!")
            .setContentText("$currentTaskTitle timer has finished")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(COMPLETION_NOTIFICATION_ID, notification)
    }

    private fun playCompletionSound() {
        try {
            val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(applicationContext, notification)
            ringtone.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun vibrateDevice() {
        try {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(500)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Timer Notifications",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows timer progress for tasks"
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(channel)

            val completionChannel = NotificationChannel(
                COMPLETION_CHANNEL_ID,
                "Timer Completion",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifies when timer completes"
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(completionChannel)
        }
    }

    private fun createNotification(taskTitle: String, remainingSeconds: Int): Notification {
        val minutes = remainingSeconds / 60
        val seconds = remainingSeconds % 60
        val timeText = String.format("%02d:%02d", minutes, seconds)

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Timer: $taskTitle")
            .setContentText("Time remaining: $timeText")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun updateNotification(taskTitle: String, remainingSeconds: Int) {
        val notification = createNotification(taskTitle, remainingSeconds)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
