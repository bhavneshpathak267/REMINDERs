package com.example.annussreminders.domain.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.annussreminders.data.reminder.ReminderScheduler
import com.example.annussreminders.data.repository.TodoRepository
import com.example.annussreminders.domain.model.TodoItem
import com.example.annussreminders.domain.model.TodoPriority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

enum class TodoFilter {
    ALL, TODAY, UPCOMING, COMPLETED
}

enum class TodoSort {
    DUE_DATE, PRIORITY
}

data class TodoProgress(
    val completedCount: Int = 0,
    val totalCount: Int = 0
) {
    val fraction: Float
        get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
}

class TodoViewModel(
    private val todoRepository: TodoRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filter = MutableStateFlow(TodoFilter.ALL)
    val filter: StateFlow<TodoFilter> = _filter.asStateFlow()

    private val _sort = MutableStateFlow(TodoSort.DUE_DATE)
    val sort: StateFlow<TodoSort> = _sort.asStateFlow()

    val todos: StateFlow<List<TodoItem>> = combine(
        todoRepository.getTodos(),
        _searchQuery,
        _filter,
        _sort
    ) { allTodos, query, filter, sort ->
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance()

        val filtered = allTodos.filter { todo ->
            val matchesQuery = query.isEmpty() ||
                    todo.title.contains(query, ignoreCase = true) ||
                    todo.notes.contains(query, ignoreCase = true) ||
                    todo.category.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                TodoFilter.ALL -> !todo.isDone
                TodoFilter.COMPLETED -> todo.isDone
                TodoFilter.TODAY -> {
                    if (todo.isDone || todo.dueDateMillis == null) false
                    else {
                        val todoCal = Calendar.getInstance().apply { timeInMillis = todo.dueDateMillis }
                        calendar.timeInMillis = now
                        calendar.get(Calendar.YEAR) == todoCal.get(Calendar.YEAR) &&
                                calendar.get(Calendar.DAY_OF_YEAR) == todoCal.get(Calendar.DAY_OF_YEAR)
                    }
                }
                TodoFilter.UPCOMING -> {
                    if (todo.isDone || todo.dueDateMillis == null) false
                    else todo.dueDateMillis > now
                }
            }

            matchesQuery && matchesFilter
        }

        // Sort items
        when (sort) {
            TodoSort.DUE_DATE -> filtered.sortedBy { it.dueDateMillis ?: Long.MAX_VALUE }
            TodoSort.PRIORITY -> filtered.sortedByDescending {
                when (it.priority) {
                    TodoPriority.HIGH -> 3
                    TodoPriority.MEDIUM -> 2
                    TodoPriority.LOW -> 1
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val progress: StateFlow<TodoProgress> = todoRepository.getTodos()
        .map { allTodos ->
            val completed = allTodos.count { it.isDone }
            TodoProgress(completedCount = completed, totalCount = allTodos.size)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TodoProgress()
        )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChanged(newFilter: TodoFilter) {
        _filter.value = newFilter
    }

    fun onSortChanged(newSort: TodoSort) {
        _sort.value = newSort
    }

    fun addOrUpdateTodo(
        title: String,
        notes: String,
        priority: TodoPriority,
        dueDateMillis: Long?,
        dueTimeMillis: Long?,
        category: String,
        id: String? = null
    ) {
        if (title.isBlank()) return

        viewModelScope.launch {
            val todoItem = TodoItem(
                id = id ?: UUID.randomUUID().toString(),
                title = title.trim(),
                notes = notes.trim(),
                priority = priority,
                dueDateMillis = dueDateMillis,
                dueTimeMillis = dueTimeMillis,
                category = category.ifBlank { "General" },
                isDone = false,
                createdAt = System.currentTimeMillis()
            )
            todoRepository.saveTodo(todoItem)
            reminderScheduler.scheduleTodo(todoItem)
        }
    }

    fun toggleDone(todo: TodoItem) {
        viewModelScope.launch {
            val updated = todo.copy(isDone = !todo.isDone)
            todoRepository.saveTodo(updated)
            if (updated.isDone) {
                reminderScheduler.cancelTodo(updated.id)
            } else {
                reminderScheduler.scheduleTodo(updated)
            }
        }
    }

    fun deleteTodo(id: String) {
        viewModelScope.launch {
            todoRepository.deleteTodo(id)
            reminderScheduler.cancelTodo(id)
        }
    }
}

class TodoViewModelFactory(
    private val todoRepository: TodoRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TodoViewModel(todoRepository, reminderScheduler) as T
    }
}
