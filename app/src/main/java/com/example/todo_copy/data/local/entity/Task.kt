package com.example.todo_copy.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val emoji: String = "📝",
    val timerDuration: Int = 5, // in minutes
    val createdAt: Long = System.currentTimeMillis()
)
