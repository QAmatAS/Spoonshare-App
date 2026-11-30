package com.example.mapboxtestapp.data.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val userId: String = "",
    val role: String = ROLE_CONTRIBUTOR,
    val displayName: String = name,
    val avatarUrl: String = "",
    val bio: String = "",
    val phone: String = "",
    val totalSubmitted: Int = 0,
    val totalApproved: Int = 0,
    val rating: Double = 0.0,
    val createdAt: String? = null,
    val updatedAt: String? = null,
) {
    val isAdmin: Boolean get() = role.trim().equals(ROLE_ADMIN, ignoreCase = true)

    companion object {
        const val ROLE_CONTRIBUTOR = "contributor"
        const val ROLE_ADMIN = "admin"
    }
}
