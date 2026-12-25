package com.example.annussreminders.domain.model

import com.example.annussreminders.data.local.NoteEntity
import java.util.UUID

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val reminderEnabled: Boolean = false,
    val reminderTimeMillis: Long? = null,
    val isCompletedReminder: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val label: String = "General",
    val repeatRule: String = "NONE" // NONE, DAILY, WEEKLY
)

fun NoteEntity.toDomainModel(): Note {
    return Note(
        id = id,
        title = title,
        body = body,
        reminderEnabled = reminderEnabled,
        reminderTimeMillis = reminderTimeMillis,
        isCompletedReminder = isCompletedReminder,
        updatedAt = updatedAt,
        isPinned = isPinned,
        label = label,
        repeatRule = repeatRule
    )
}

fun Note.toEntity(): NoteEntity {
    return NoteEntity(
        id = id,
        title = title,
        body = body,
        reminderEnabled = reminderEnabled,
        reminderTimeMillis = reminderTimeMillis,
        isCompletedReminder = isCompletedReminder,
        updatedAt = updatedAt,
        isPinned = isPinned,
        label = label,
        repeatRule = repeatRule
    )
}
