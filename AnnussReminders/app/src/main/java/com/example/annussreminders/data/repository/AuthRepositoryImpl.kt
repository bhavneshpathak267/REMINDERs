package com.example.annussreminders.data.repository

import com.example.annussreminders.domain.model.AuthUser
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(
    private val firebaseAuthSupplier: () -> FirebaseAuth? = {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }
    }
) : AuthRepository {

    private val auth: FirebaseAuth?
        get() = firebaseAuthSupplier()

    override fun isUserSignedIn(): Boolean {
        return auth?.currentUser != null
    }

    override fun getCurrentUser(): AuthUser? {
        return auth?.currentUser?.toDomainUser()
    }

    override suspend fun signInWithEmail(email: String, pass: String): Result<AuthUser> =
        withContext(Dispatchers.IO) {
            runCatching {
                val firebaseAuth = auth
                    ?: throw IllegalStateException("FirebaseAuth is not initialized. Ensure google-services.json is added.")
                val authResult = firebaseAuth.signInWithEmailAndPassword(email.trim(), pass).await()
                val user = authResult.user?.toDomainUser()
                    ?: throw IllegalStateException("User sign-in succeeded but current user is null.")
                user
            }
        }

    override suspend fun signUpWithEmail(email: String, pass: String): Result<AuthUser> =
        withContext(Dispatchers.IO) {
            runCatching {
                val firebaseAuth = auth
                    ?: throw IllegalStateException("FirebaseAuth is not initialized. Ensure google-services.json is added.")
                val authResult = firebaseAuth.createUserWithEmailAndPassword(email.trim(), pass).await()
                val user = authResult.user?.toDomainUser()
                    ?: throw IllegalStateException("User sign-up succeeded but current user is null.")
                user
            }
        }

    override suspend fun signInWithGoogleToken(idToken: String): Result<AuthUser> =
        withContext(Dispatchers.IO) {
            runCatching {
                val firebaseAuth = auth
                    ?: throw IllegalStateException("FirebaseAuth is not initialized. Ensure google-services.json is added.")
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = firebaseAuth.signInWithCredential(credential).await()
                val user = authResult.user?.toDomainUser()
                    ?: throw IllegalStateException("Google sign-in succeeded but current user is null.")
                user
            }
        }

    override suspend fun signOut(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                auth?.signOut()
                Unit
            }
        }

    private fun FirebaseUser.toDomainUser(): AuthUser {
        return AuthUser(
            uid = uid,
            email = email,
            displayName = displayName,
            photoUrl = photoUrl?.toString()
        )
    }
}
