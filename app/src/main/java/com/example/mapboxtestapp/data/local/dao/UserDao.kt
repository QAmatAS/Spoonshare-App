package com.example.mapboxtestapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.mapboxtestapp.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

/** Cached `/api/me` profile. One row today; the table allows more for future use. */
@Dao
interface UserDao {

    @Upsert
    suspend fun upsert(user: UserEntity)

    @Query("SELECT * FROM users ORDER BY cachedAt DESC LIMIT 1")
    fun observeCurrent(): Flow<UserEntity?>

    @Query("SELECT * FROM users ORDER BY cachedAt DESC LIMIT 1")
    suspend fun current(): UserEntity?

    @Query("DELETE FROM users")
    suspend fun clear()
}
