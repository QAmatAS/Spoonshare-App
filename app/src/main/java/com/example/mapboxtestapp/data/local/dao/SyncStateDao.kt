package com.example.mapboxtestapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.mapboxtestapp.data.local.entity.SyncStateEntity
import kotlinx.coroutines.flow.Flow

/** Cursors and timestamps for the sync engine. */
@Dao
interface SyncStateDao {

    @Upsert
    suspend fun upsert(state: SyncStateEntity)

    @Query("SELECT * FROM sync_state WHERE scope = :scope")
    suspend fun get(scope: String): SyncStateEntity?

    @Query("SELECT * FROM sync_state WHERE scope = :scope")
    fun observe(scope: String): Flow<SyncStateEntity?>

    @Query("DELETE FROM sync_state")
    suspend fun clear()
}
