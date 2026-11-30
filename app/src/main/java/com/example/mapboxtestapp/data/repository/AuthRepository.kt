package com.example.mapboxtestapp.data.repository

import com.example.mapboxtestapp.data.model.User

sealed interface AuthResult {
    data class Success(
        val user: User,
        val token: String? = null,
    ) : AuthResult

    data class Error(val message: String, val code: Int? = null) : AuthResult
}

interface AuthRepository {
    suspend fun login(email: String, password: String): AuthResult

    suspend fun register(name: String, email: String, password: String): AuthResult

    suspend fun getCurrentUser(): AuthResult
}
