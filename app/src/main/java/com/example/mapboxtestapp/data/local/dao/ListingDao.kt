package com.example.mapboxtestapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.mapboxtestapp.data.local.entity.ListingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ListingDao {
    @Query("SELECT * FROM listings ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE foodId = :foodId")
    fun observeById(foodId: String): Flow<ListingEntity?>

    @Query("SELECT * FROM listings WHERE contributorId = :contributorId ORDER BY createdAt DESC")
    fun observeOwned(contributorId: String): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE foodId = :foodId")
    suspend fun findById(foodId: String): ListingEntity?

    @Upsert
    suspend fun upsertAll(listings: List<ListingEntity>)

    @Upsert
    suspend fun upsert(listing: ListingEntity)

    @Query(
        """
        DELETE FROM listings
        WHERE foodId NOT IN (:foodIds)
          AND verificationStatus != 'rejected'
          AND status != 'cancelled'
        """
    )
    suspend fun deleteMissing(foodIds: List<String>)

    @Query("DELETE FROM listings")
    suspend fun clear()

    @Query("DELETE FROM listings WHERE foodId = :foodId")
    suspend fun deleteById(foodId: String)

    @Query("SELECT COUNT(*) FROM listings")
    suspend fun count(): Int

    @Query(
        "SELECT foodId, contributorName, contributorPhone, contributorAvatar FROM listings"
    )
    suspend fun contributorSnapshot(): List<ContributorSnapshot>

    @Query(
        """
        DELETE FROM listings
        WHERE contributorId = :contributorId
          AND foodId NOT IN (:foodIds)
          AND syncState = 'SYNCED'
        """
    )
    suspend fun deleteMissingOwned(contributorId: String, foodIds: List<String>)

    @Query("SELECT * FROM listings WHERE syncState != 'SYNCED'")
    suspend fun pendingSyncRows(): List<ListingEntity>
}

data class ContributorSnapshot(
    val foodId: String,
    val contributorName: String?,
    val contributorPhone: String?,
    val contributorAvatar: String?,
)
