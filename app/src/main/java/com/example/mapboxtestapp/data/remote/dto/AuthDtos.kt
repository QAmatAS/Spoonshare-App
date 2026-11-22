package com.example.mapboxtestapp.data.remote.dto

import com.google.gson.annotations.SerializedName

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

/** Body for `POST /api/register`. */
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

/**
 * Public user shape returned by the backend (`/api/login`, `/api/register`, `/api/me`).
 *
 * `/api/me` adds [stats]; the auth endpoints leave it `null`.
 */
data class ApiUser(
    val id: String? = null,
    @SerializedName("user_id") val userId: String? = null,
    val name: String? = null,
    val email: String? = null,
    val role: String? = null,
    @SerializedName("personal_info") val personalInfo: PersonalInfoDto? = null,
    val stats: UserStatsDto? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

/** Profile details a user can edit (and that other users may see). */
data class PersonalInfoDto(
    @SerializedName("display_name") val displayName: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    val bio: String? = null,
    val phone: String? = null,
)

/** Derived counters returned by `GET /api/me`. */
data class UserStatsDto(
    @SerializedName("total_shared_submitted") val totalSharedSubmitted: Int? = null,
    @SerializedName("total_shared_approved") val totalSharedApproved: Int? = null,
    val rating: Double? = null,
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
