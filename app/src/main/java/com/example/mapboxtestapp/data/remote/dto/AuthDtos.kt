package com.example.mapboxtestapp.data.remote.dto

/**
 * Request/response bodies for the authentication endpoints.
 *
 * Fields are nullable/defaulted on purpose: Gson does not run Kotlin
 * constructors, so a missing JSON field would otherwise crash at runtime.
 */

/** Body for `POST /api/login`. */
data class LoginRequest(
    val email: String,
    val password: String,
)

/** Body for `POST /api/users` (register). */
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
)

/** Success response of `POST /api/login`. */
data class LoginResponse(
    val token: String? = null,
    val tokenType: String? = null,
    val expiresIn: String? = null,
    val user: ApiUser? = null,
)

/** Public user shape returned by the backend. */
data class ApiUser(
    val id: String? = null,
    val name: String? = null,
    val email: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

/** Envelope used by endpoints that wrap their payload in `{ "data": ... }`. */
data class DataEnvelope<T>(
    val data: T? = null,
)

/** Error shape returned by the backend: `{ "error": { "message": "..." } }`. */
data class ErrorEnvelope(
    val error: ErrorBody? = null,
) {
    data class ErrorBody(
        val message: String? = null,
    )
}
