package com.example.annussreminders.data.repository

import com.example.annussreminders.domain.model.AuthUser

interface AuthRepository {
    fun isUserSignedIn(): Boolean
    fun getCurrentUser(): AuthUser?
    suspend fun signInWithEmail(email: String, pass: String): Result<AuthUser>
    suspend fun signUpWithEmail(email: String, pass: String): Result<AuthUser>
    suspend fun signInWithGoogleToken(idToken: String): Result<AuthUser>
    suspend fun signOut(): Result<Unit>
    suspend fun reloadUserAndCheckVerified(): Result<Boolean>
    suspend fun resendVerificationEmail(): Result<Unit>
    suspend fun checkSessionOnStartup(): Boolean
}
