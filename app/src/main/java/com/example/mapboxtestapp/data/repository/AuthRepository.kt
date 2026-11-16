package com.example.mapboxtestapp.data.repository

import com.example.mapboxtestapp.data.model.User

/**
 * Result wrapper for authentication operations.
 */
sealed interface AuthResult {
    data class Success(
        val user: User,
        /** JWT returned by the backend; null for operations that do not issue one. */
        val token: String? = null,
    ) : AuthResult

    data class Error(val message: String) : AuthResult
}

/**
 * Repository interface for authentication logic.
 */
interface AuthRepository {
    suspend fun login(email: String, password: String): AuthResult

    suspend fun register(name: String, email: String, password: String): AuthResult
}
