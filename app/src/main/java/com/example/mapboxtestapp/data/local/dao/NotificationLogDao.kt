package com.example.mapboxtestapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mapboxtestapp.data.local.entity.NotificationLogEntity

/** Dedupe log for notification polling (`food_id` → last notified time). */
@Dao
interface NotificationLogDao {

    @Query("SELECT EXISTS(SELECT 1 FROM notification_log WHERE foodId = :foodId)")
    suspend fun isNotified(foodId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markNotified(entry: NotificationLogEntity)

    @Query("DELETE FROM notification_log WHERE notifiedAt < :cutoff")
    suspend fun pruneBefore(cutoff: Long)

    @Query("DELETE FROM notification_log")
    suspend fun clear()

    @Query("SELECT COUNT(*) FROM notification_log")
    suspend fun count(): Int
}
