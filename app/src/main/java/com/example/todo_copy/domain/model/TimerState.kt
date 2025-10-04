package com.example.todo_copy.domain.model

enum class TimerStatus {
    IDLE,
    RUNNING,
    PAUSED,
    COMPLETED
}

data class TimerState(
    val taskId: Long,
    val startTime: Long,
    val durationMillis: Long,
    val remainingMillis: Long,
    val status: TimerStatus
)
