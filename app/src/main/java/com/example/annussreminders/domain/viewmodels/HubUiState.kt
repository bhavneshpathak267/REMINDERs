package com.example.annussreminders.domain.viewmodels

import com.example.annussreminders.domain.model.AuthUser

data class HubUiState(
    val currentUser: AuthUser? = null,
    val activeRemindersCount: Int = 0,
    val pendingTodosCount: Int = 0,
    val totalNotesCount: Int = 0,
    val pinnedNotesCount: Int = 0,
    val totalTodosCount: Int = 0,
    val completedTodosCount: Int = 0,
    val isLoading: Boolean = false
)
