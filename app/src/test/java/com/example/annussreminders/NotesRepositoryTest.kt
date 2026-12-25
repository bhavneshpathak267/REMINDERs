package com.example.annussreminders

import com.example.annussreminders.data.local.NoteDao
import com.example.annussreminders.data.local.NoteEntity
import com.example.annussreminders.data.repository.NotesRepositoryImpl
import com.example.annussreminders.domain.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class NotesRepositoryTest {

    private lateinit var fakeDao: FakeNoteDao
    private lateinit var repository: NotesRepositoryImpl

    @Before
    fun setup() {
        fakeDao = FakeNoteDao()
        repository = NotesRepositoryImpl(fakeDao)
    }

    @Test
    fun saveAndGetNote_success() = runBlocking {
        val note = Note(id = "note-1", title = "Test Note", body = "Test Body")
        repository.saveNote(note)

        val retrieved = repository.getNoteById("note-1")
        assertNotNull(retrieved)
        assertEquals("Test Note", retrieved?.title)
        assertEquals("Test Body", retrieved?.body)
    }

    @Test
    fun deleteNote_success() = runBlocking {
        val note = Note(id = "note-2", title = "To Delete", body = "Body")
        repository.saveNote(note)
        repository.deleteNote("note-2")

        val notes = repository.getNotes().first()
        assertEquals(0, notes.size)
    }

    private class FakeNoteDao : NoteDao {
        private val notesMap = mutableMapOf<String, NoteEntity>()

        override fun getAllNotes(): Flow<List<NoteEntity>> {
            return flowOf(notesMap.values.toList())
        }

        override fun getNoteById(id: String): NoteEntity? {
            return notesMap[id]
        }

        override fun upsertNote(note: NoteEntity) {
            notesMap[note.id] = note
        }

        override fun deleteNote(note: NoteEntity) {
            notesMap.remove(note.id)
        }

        override fun deleteNoteById(id: String) {
            notesMap.remove(id)
        }

        override fun getActiveRemindersCount(): Flow<Int> {
            val count = notesMap.values.count { it.reminderEnabled && !it.isCompletedReminder }
            return flowOf(count)
        }
    }
}
