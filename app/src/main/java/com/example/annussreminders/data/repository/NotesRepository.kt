package com.example.annussreminders.data.repository

import com.example.annussreminders.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NotesRepository {
    fun getNotes(): Flow<List<Note>>
    suspend fun getNoteById(id: String): Note?
    suspend fun saveNote(note: Note)
    suspend fun deleteNote(id: String)
    fun getActiveRemindersCount(): Flow<Int>
}
