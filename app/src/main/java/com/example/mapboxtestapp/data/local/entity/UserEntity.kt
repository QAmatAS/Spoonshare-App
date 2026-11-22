package com.example.mapboxtestapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cached copy of `GET /api/me` so the profile and role checks work offline.
 *
 * @property userId Business id (`usr_…`); doubles as the primary key.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val displayName: String,
    val avatarUrl: String,
    val bio: String,
    val phone: String,
    val totalSubmitted: Int,
    val totalApproved: Int,
    val rating: Double,
    val createdAt: String?,
    val updatedAt: String?,
    val cachedAt: Long,
)
