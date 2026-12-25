package com.example.annussreminders.data.repository

import com.example.annussreminders.domain.model.TodoItem
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun getTodos(): Flow<List<TodoItem>>
    suspend fun getTodoById(id: String): TodoItem?
    suspend fun saveTodo(todo: TodoItem)
    suspend fun deleteTodo(id: String)
    fun getPendingTodosCount(): Flow<Int>
}
