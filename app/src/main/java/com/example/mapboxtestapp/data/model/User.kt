package com.example.mapboxtestapp.data.model

/**
 * Data model representing an authenticated user.
 *
 * Mirrors the `user` object returned by the backend:
 * `{ id, name, email, createdAt, updatedAt }`.
 */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)
