package com.example.annussreminders.domain.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.annussreminders.data.reminder.ReminderScheduler
import com.example.annussreminders.data.repository.NotesRepository
import com.example.annussreminders.domain.model.Note
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class NotesFilter {
    ALL, WITH_REMINDERS
}

data class NoteEditorState(
    val id: String? = null,
    val title: String = "",
    val body: String = "",
    val reminderEnabled: Boolean = false,
    val reminderTimeMillis: Long? = null,
    val isPinned: Boolean = false,
    val label: String = "General",
    val repeatRule: String = "NONE",
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)

class NotesViewModel(
    private val notesRepository: NotesRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filter = MutableStateFlow(NotesFilter.ALL)
    val filter: StateFlow<NotesFilter> = _filter.asStateFlow()

    private val _selectedLabel = MutableStateFlow<String?>(null)
    val selectedLabel: StateFlow<String?> = _selectedLabel.asStateFlow()

    val notes: StateFlow<List<Note>> = combine(
        notesRepository.getNotes(),
        _searchQuery,
        _filter,
        _selectedLabel
    ) { allNotes, query, filter, label ->
        val filtered = allNotes.filter { note ->
            val matchesQuery = query.isEmpty() ||
                    note.title.contains(query, ignoreCase = true) ||
                    note.body.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                NotesFilter.ALL -> true
                NotesFilter.WITH_REMINDERS -> note.reminderEnabled
            }

            val matchesLabel = label == null || note.label.equals(label, ignoreCase = true)

            matchesQuery && matchesFilter && matchesLabel
        }

        // Sort: pinned notes first, then by updatedAt descending
        filtered.sortedWith(
            compareByDescending<Note> { it.isPinned }
                .thenByDescending { it.updatedAt }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _editorState = MutableStateFlow(NoteEditorState())
    val editorState: StateFlow<NoteEditorState> = _editorState.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChanged(newFilter: NotesFilter) {
        _filter.value = newFilter
    }

    fun onLabelSelected(label: String?) {
        _selectedLabel.value = label
    }

    fun loadNoteForEditing(noteId: String?) {
        if (noteId.isNullOrEmpty()) {
            _editorState.value = NoteEditorState()
            return
        }

        viewModelScope.launch {
            val existingNote = notesRepository.getNoteById(noteId)
            if (existingNote != null) {
                _editorState.value = NoteEditorState(
                    id = existingNote.id,
                    title = existingNote.title,
                    body = existingNote.body,
                    reminderEnabled = existingNote.reminderEnabled,
                    reminderTimeMillis = existingNote.reminderTimeMillis,
                    isPinned = existingNote.isPinned,
                    label = existingNote.label,
                    repeatRule = existingNote.repeatRule
                )
            } else {
                _editorState.value = NoteEditorState()
            }
        }
    }

    fun onTitleChanged(title: String) {
        _editorState.update { it.copy(title = title, errorMessage = null) }
    }

    fun onBodyChanged(body: String) {
        _editorState.update { it.copy(body = body, errorMessage = null) }
    }

    fun onReminderToggle(enabled: Boolean) {
        _editorState.update { state ->
            val defaultTime = if (enabled && state.reminderTimeMillis == null) {
                System.currentTimeMillis() + (30 * 60 * 1000L)
            } else {
                state.reminderTimeMillis
            }
            state.copy(
                reminderEnabled = enabled,
                reminderTimeMillis = if (enabled) defaultTime else null
            )
        }
    }

    fun onReminderTimeSet(timeMillis: Long) {
        _editorState.update {
            it.copy(
                reminderEnabled = true,
                reminderTimeMillis = timeMillis
            )
        }
    }

    fun onPinToggle(isPinned: Boolean) {
        _editorState.update { it.copy(isPinned = isPinned) }
    }

    fun onLabelChanged(label: String) {
        _editorState.update { it.copy(label = label) }
    }

    fun onRepeatRuleChanged(rule: String) {
        _editorState.update { it.copy(repeatRule = rule) }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            val updated = note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis())
            notesRepository.saveNote(updated)
        }
    }

    fun saveNote(onSaved: () -> Unit) {
        val current = _editorState.value
        val title = current.title.trim()
        val body = current.body.trim()

        if (title.isEmpty() && body.isEmpty()) {
            _editorState.update { it.copy(errorMessage = "Note cannot be empty.") }
            return
        }

        val noteId = current.id ?: UUID.randomUUID().toString()
        val noteToSave = Note(
            id = noteId,
            title = title.ifEmpty { "Untitled Note" },
            body = body,
            reminderEnabled = current.reminderEnabled,
            reminderTimeMillis = if (current.reminderEnabled) current.reminderTimeMillis else null,
            isPinned = current.isPinned,
            label = current.label.ifBlank { "General" },
            repeatRule = current.repeatRule,
            updatedAt = System.currentTimeMillis()
        )

        viewModelScope.launch {
            notesRepository.saveNote(noteToSave)
            if (noteToSave.reminderEnabled && noteToSave.reminderTimeMillis != null) {
                reminderScheduler.schedule(noteToSave)
            } else {
                reminderScheduler.cancel(noteId)
            }
            _editorState.update { it.copy(isSaved = true) }
            onSaved()
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            notesRepository.deleteNote(noteId)
            reminderScheduler.cancel(noteId)
        }
    }
}

class NotesViewModelFactory(
    private val notesRepository: NotesRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NotesViewModel(notesRepository, reminderScheduler) as T
    }
}
