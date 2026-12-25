package com.example.annussreminders.domain.model

import com.example.annussreminders.data.local.TodoEntity
import java.util.UUID

enum class TodoPriority {
    LOW, MEDIUM, HIGH
}

data class TodoItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val notes: String = "",
    val priority: TodoPriority = TodoPriority.MEDIUM,
    val dueDateMillis: Long? = null,
    val dueTimeMillis: Long? = null,
    val category: String = "General",
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

fun TodoEntity.toDomainModel(): TodoItem {
    val priorityEnum = try {
        TodoPriority.valueOf(priority)
    } catch (e: Exception) {
        TodoPriority.MEDIUM
    }

    return TodoItem(
        id = id,
        title = title,
        notes = notes,
        priority = priorityEnum,
        dueDateMillis = dueDateMillis,
        dueTimeMillis = dueTimeMillis,
        category = category,
        isDone = isDone,
        createdAt = createdAt
    )
}

fun TodoItem.toEntity(): TodoEntity {
    return TodoEntity(
        id = id,
        title = title,
        notes = notes,
        priority = priority.name,
        dueDateMillis = dueDateMillis,
        dueTimeMillis = dueTimeMillis,
        category = category,
        isDone = isDone,
        createdAt = createdAt
    )
}
