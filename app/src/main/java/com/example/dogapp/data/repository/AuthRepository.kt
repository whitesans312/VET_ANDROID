package com.example.dogapp.data.repository

import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {
    suspend fun login(email: String, pass: String): Result<AuthResult> {
        return runCatching {
            firebaseAuth.signInWithEmailAndPassword(email, pass).await()
        }
    }

    suspend fun register(email: String, pass: String): Result<AuthResult> {
        return runCatching {
            firebaseAuth.createUserWithEmailAndPassword(email, pass).await()
        }
    }

    fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }
}
