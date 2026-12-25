package com.example.annussreminders

import com.example.annussreminders.data.local.TodoDao
import com.example.annussreminders.data.local.TodoEntity
import com.example.annussreminders.data.repository.TodoRepositoryImpl
import com.example.annussreminders.domain.model.TodoItem
import com.example.annussreminders.domain.model.TodoPriority
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class TodoRepositoryTest {

    private lateinit var fakeDao: FakeTodoDao
    private lateinit var repository: TodoRepositoryImpl

    @Before
    fun setup() {
        fakeDao = FakeTodoDao()
        repository = TodoRepositoryImpl(fakeDao)
    }

    @Test
    fun saveAndGetTodo_success() = runBlocking {
        val todo = TodoItem(id = "todo-1", title = "Buy Groceries", priority = TodoPriority.HIGH)
        repository.saveTodo(todo)

        val retrieved = repository.getTodoById("todo-1")
        assertNotNull(retrieved)
        assertEquals("Buy Groceries", retrieved?.title)
        assertEquals(TodoPriority.HIGH, retrieved?.priority)
    }

    @Test
    fun pendingTodosCount_works() = runBlocking {
        val todo1 = TodoItem(id = "todo-1", title = "Task 1", isDone = false)
        val todo2 = TodoItem(id = "todo-2", title = "Task 2", isDone = true)
        repository.saveTodo(todo1)
        repository.saveTodo(todo2)

        val pendingCount = repository.getPendingTodosCount().first()
        assertEquals(1, pendingCount)
    }

    private class FakeTodoDao : TodoDao {
        private val todosMap = mutableMapOf<String, TodoEntity>()

        override fun getAllTodos(): Flow<List<TodoEntity>> {
            return flowOf(todosMap.values.toList())
        }

        override fun getTodoById(id: String): TodoEntity? {
            return todosMap[id]
        }

        override fun upsertTodo(todo: TodoEntity) {
            todosMap[todo.id] = todo
        }

        override fun deleteTodoById(id: String) {
            todosMap.remove(id)
        }

        override fun getPendingTodosCount(): Flow<Int> {
            val count = todosMap.values.count { !it.isDone }
            return flowOf(count)
        }
    }
}
