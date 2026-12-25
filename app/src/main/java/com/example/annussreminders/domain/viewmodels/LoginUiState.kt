package com.example.annussreminders.domain.viewmodels

import com.example.annussreminders.domain.model.AuthUser

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isSignUp: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val user: AuthUser? = null,
    val isAuthenticated: Boolean = false,
    val passwordVisible: Boolean = false,
    val showVerificationPrompt: Boolean = false,
    val verificationEmail: String = ""
)
