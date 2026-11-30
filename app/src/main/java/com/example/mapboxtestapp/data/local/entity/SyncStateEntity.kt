package com.example.mapboxtestapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_state")
data class SyncStateEntity(
    @PrimaryKey val scope: String,
    val lastSyncedAt: Long,
    val cursor: String? = null,
) {
    companion object {
        const val SCOPE_FEED = "feed"
        const val SCOPE_ME = "me"
        const val SCOPE_NOTIFICATIONS = "notifications"
    }
}
