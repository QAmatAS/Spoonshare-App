package com.example.mapboxtestapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Dedupe log for local notifications. A `food_id` is recorded only after its notification
 * was actually posted, so polls/reboots cannot replay the same listing.
 */
@Entity(tableName = "notification_log")
data class NotificationLogEntity(
    @PrimaryKey val foodId: String,
    val notifiedAt: Long,
)
