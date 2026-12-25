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
        val firebaseUser = auth?.currentUser ?: return false
        return firebaseUser.isEmailVerified
    }

    override fun getCurrentUser(): AuthUser? {
        val firebaseUser = auth?.currentUser ?: return null
        if (!firebaseUser.isEmailVerified) return null
        return firebaseUser.toDomainUser()
    }

    override suspend fun checkSessionOnStartup(): Boolean = withContext(Dispatchers.IO) {
        val firebaseUser = auth?.currentUser ?: return@withContext false
        try {
            firebaseUser.reload().await()
        } catch (e: Exception) {
            // Offline or transient network failure: don't log out existing verified user!
        }
        return@withContext firebaseUser.isEmailVerified
    }

    override suspend fun signInWithEmail(email: String, pass: String): Result<AuthUser> =
        withContext(Dispatchers.IO) {
            runCatching {
                val firebaseAuth = auth
                    ?: throw IllegalStateException("FirebaseAuth is not initialized. Ensure google-services.json is added.")
                val authResult = firebaseAuth.signInWithEmailAndPassword(email.trim(), pass).await()
                val firebaseUser = authResult.user
                    ?: throw IllegalStateException("User sign-in succeeded but current user is null.")

                if (!firebaseUser.isEmailVerified) {
                    firebaseAuth.signOut()
                    throw IllegalStateException("Email not verified. Please check your inbox and verify your email before signing in.")
                }
                firebaseUser.toDomainUser()
            }
        }

    override suspend fun signUpWithEmail(email: String, pass: String): Result<AuthUser> =
        withContext(Dispatchers.IO) {
            runCatching {
                val firebaseAuth = auth
                    ?: throw IllegalStateException("FirebaseAuth is not initialized. Ensure google-services.json is added.")
                val authResult = firebaseAuth.createUserWithEmailAndPassword(email.trim(), pass).await()
                val firebaseUser = authResult.user
                    ?: throw IllegalStateException("User sign-up succeeded but current user is null.")

                firebaseUser.sendEmailVerification().await()
                firebaseUser.toDomainUser()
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

    override suspend fun reloadUserAndCheckVerified(): Result<Boolean> =
        withContext(Dispatchers.IO) {
            runCatching {
                val firebaseUser = auth?.currentUser
                    ?: return@runCatching false
                firebaseUser.reload().await()
                firebaseUser.isEmailVerified
            }
        }

    override suspend fun resendVerificationEmail(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val firebaseUser = auth?.currentUser
                    ?: throw IllegalStateException("No authenticated user to resend verification email.")
                firebaseUser.sendEmailVerification().await()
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
