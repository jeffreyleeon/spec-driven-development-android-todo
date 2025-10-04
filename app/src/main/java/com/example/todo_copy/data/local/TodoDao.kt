package com.example.todo_copy.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.todo_copy.data.local.entity.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<Task>>
    
    @Insert
    suspend fun insertTask(task: Task): Long
    
    @Delete
    suspend fun deleteTask(task: Task)
    
    @Update
    suspend fun updateTask(task: Task)
}
