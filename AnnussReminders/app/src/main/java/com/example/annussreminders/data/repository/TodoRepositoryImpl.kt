package com.example.annussreminders.data.repository

import com.example.annussreminders.data.local.TodoDao
import com.example.annussreminders.domain.model.TodoItem
import com.example.annussreminders.domain.model.toDomainModel
import com.example.annussreminders.domain.model.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TodoRepositoryImpl(
    private val todoDao: TodoDao
) : TodoRepository {

    override fun getTodos(): Flow<List<TodoItem>> {
        return todoDao.getAllTodos().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getTodoById(id: String): TodoItem? = withContext(Dispatchers.IO) {
        todoDao.getTodoById(id)?.toDomainModel()
    }

    override suspend fun saveTodo(todo: TodoItem): Unit = withContext(Dispatchers.IO) {
        todoDao.upsertTodo(todo.toEntity())
        Unit
    }

    override suspend fun deleteTodo(id: String): Unit = withContext(Dispatchers.IO) {
        todoDao.deleteTodoById(id)
        Unit
    }

    override fun getPendingTodosCount(): Flow<Int> {
        return todoDao.getPendingTodosCount()
    }
}
