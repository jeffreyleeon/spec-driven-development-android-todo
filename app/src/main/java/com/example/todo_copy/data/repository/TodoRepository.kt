package com.example.todo_copy.data.repository

import com.example.todo_copy.data.local.TodoDao
import com.example.todo_copy.data.local.entity.Task
import kotlinx.coroutines.flow.Flow

class TodoRepository(private val todoDao: TodoDao) {
    val allTasks: Flow<List<Task>> = todoDao.getAllTasks()
    
    suspend fun addTask(task: Task): Long {
        return todoDao.insertTask(task)
    }
    
    suspend fun deleteTask(task: Task) {
        todoDao.deleteTask(task)
    }
    
    suspend fun updateTask(task: Task) {
        todoDao.updateTask(task)
    }
}
