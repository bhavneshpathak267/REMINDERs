package com.example.annussreminders.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val body: String,
    val reminderEnabled: Boolean,
    val reminderTimeMillis: Long?,
    val isCompletedReminder: Boolean,
    val updatedAt: Long,
    val isPinned: Boolean = false,
    val label: String = "General",
    val repeatRule: String = "NONE"
)
