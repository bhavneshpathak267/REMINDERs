package com.example.annussreminders.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val notes: String,
    val priority: String,
    val dueDateMillis: Long?,
    val dueTimeMillis: Long?,
    val category: String,
    val isDone: Boolean,
    val createdAt: Long
)
