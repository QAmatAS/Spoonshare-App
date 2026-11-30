package com.example.mapboxtestapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notification_log")
data class NotificationLogEntity(
    @PrimaryKey val foodId: String,
    val notifiedAt: Long,
)
