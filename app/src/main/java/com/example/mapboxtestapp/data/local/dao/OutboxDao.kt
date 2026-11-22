package com.example.mapboxtestapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mapboxtestapp.data.local.entity.OutboxEntity
import kotlinx.coroutines.flow.Flow

/** Queue of pending writes, drained by the outbox worker/processor. */
@Dao
interface OutboxDao {

    @Insert
    suspend fun insert(entry: OutboxEntity): Long

    @Update
    suspend fun update(entry: OutboxEntity)

    @Delete
    suspend fun delete(entry: OutboxEntity)

    @Query("SELECT * FROM outbox ORDER BY createdAt ASC, id ASC")
    suspend fun pending(): List<OutboxEntity>

    @Query("SELECT * FROM outbox ORDER BY createdAt ASC, id ASC")
    fun observeAll(): Flow<List<OutboxEntity>>

    @Query("SELECT * FROM outbox WHERE foodId = :foodId ORDER BY createdAt ASC, id ASC")
    suspend fun pendingFor(foodId: String): List<OutboxEntity>

    @Query("SELECT COUNT(*) FROM outbox")
    suspend fun count(): Int

    @Query("DELETE FROM outbox")
    suspend fun clear()
}
