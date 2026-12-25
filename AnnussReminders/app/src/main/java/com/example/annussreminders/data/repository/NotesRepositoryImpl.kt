package com.example.annussreminders.data.repository

import com.example.annussreminders.data.local.NoteDao
import com.example.annussreminders.domain.model.Note
import com.example.annussreminders.domain.model.toDomainModel
import com.example.annussreminders.domain.model.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class NotesRepositoryImpl(
    private val noteDao: NoteDao
) : NotesRepository {

    override fun getNotes(): Flow<List<Note>> {
        return noteDao.getAllNotes().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getNoteById(id: String): Note? = withContext(Dispatchers.IO) {
        noteDao.getNoteById(id)?.toDomainModel()
    }

    override suspend fun saveNote(note: Note): Unit = withContext(Dispatchers.IO) {
        noteDao.upsertNote(note.toEntity())
        Unit
    }

    override suspend fun deleteNote(id: String): Unit = withContext(Dispatchers.IO) {
        noteDao.deleteNoteById(id)
        Unit
    }

    override fun getActiveRemindersCount(): Flow<Int> {
        return noteDao.getActiveRemindersCount()
    }
}
