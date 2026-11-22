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

    /**
     * @property code HTTP status when the failure came from the server; `null` for
     *   network/parse failures. `401` means the stored session is no longer valid.
     */
    data class Error(val message: String, val code: Int? = null) : AuthResult
}

/**
 * Repository interface for authentication logic.
 */
interface AuthRepository {
    suspend fun login(email: String, password: String): AuthResult

    suspend fun register(name: String, email: String, password: String): AuthResult

    /** `GET /api/me` - the signed-in user with role and derived stats. */
    suspend fun getCurrentUser(): AuthResult
}
