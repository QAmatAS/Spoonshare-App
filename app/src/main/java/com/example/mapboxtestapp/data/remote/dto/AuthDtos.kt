package com.example.mapboxtestapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
)

data class LoginResponse(
    val token: String? = null,
    val tokenType: String? = null,
    val expiresIn: String? = null,
    val user: ApiUser? = null,
)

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

data class PersonalInfoDto(
    @SerializedName("display_name") val displayName: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    val bio: String? = null,
    val phone: String? = null,
)

data class UserStatsDto(
    @SerializedName("total_shared_submitted") val totalSharedSubmitted: Int? = null,
    @SerializedName("total_shared_approved") val totalSharedApproved: Int? = null,
    val rating: Double? = null,
)

data class DataEnvelope<T>(
    val data: T? = null,
)

data class ErrorEnvelope(
    val error: ErrorBody? = null,
) {
    data class ErrorBody(
        val message: String? = null,
    )
}
