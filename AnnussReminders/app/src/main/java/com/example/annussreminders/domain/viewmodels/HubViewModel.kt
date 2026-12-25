package com.example.annussreminders.domain.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.annussreminders.data.repository.AuthRepository
import com.example.annussreminders.data.repository.NotesRepository
import com.example.annussreminders.data.repository.TodoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HubViewModel(
    private val authRepository: AuthRepository,
    notesRepository: NotesRepository,
    todoRepository: TodoRepository
) : ViewModel() {

    val uiState: StateFlow<HubUiState> = combine(
        flowOf(authRepository.getCurrentUser()),
        notesRepository.getActiveRemindersCount(),
        todoRepository.getPendingTodosCount(),
        notesRepository.getNotes(),
        todoRepository.getTodos()
    ) { currentUser, activeNotesCount, pendingTodosCount, notes, todos ->
        HubUiState(
            currentUser = currentUser,
            activeRemindersCount = activeNotesCount,
            pendingTodosCount = pendingTodosCount,
            totalNotesCount = notes.size,
            pinnedNotesCount = notes.count { it.isPinned },
            totalTodosCount = todos.size,
            completedTodosCount = todos.count { it.isDone }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HubUiState(currentUser = authRepository.getCurrentUser())
    )

    fun signOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onSuccess()
        }
    }
}

class HubViewModelFactory(
    private val authRepository: AuthRepository,
    private val notesRepository: NotesRepository,
    private val todoRepository: TodoRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return HubViewModel(authRepository, notesRepository, todoRepository) as T
    }
}
