package com.example.mapboxtestapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.mapboxtestapp.data.local.entity.ListingEntity
import kotlinx.coroutines.flow.Flow

/**
 * All local listing reads and writes. The UI observes [observeAll]; the sync engine is
 * the only writer.
 */
@Dao
interface ListingDao {

    /** Feed order used by the map/list: newest first, like the API without a geo query. */
    @Query("SELECT * FROM listings ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE foodId = :foodId")
    fun observeById(foodId: String): Flow<ListingEntity?>

    /** Own listings for the Donations tab; includes rejected/cancelled rows. */
    @Query("SELECT * FROM listings WHERE contributorId = :contributorId ORDER BY createdAt DESC")
    fun observeOwned(contributorId: String): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE foodId = :foodId")
    suspend fun findById(foodId: String): ListingEntity?

    @Upsert
    suspend fun upsertAll(listings: List<ListingEntity>)

    @Upsert
    suspend fun upsert(listing: ListingEntity)

    /** Removes rows the server no longer returns; used after a complete, unfiltered pull. */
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

    /**
     * Existing contact fields, used to keep the `contributor` block from the detail
     * endpoint when the (lighter) feed payload without it overwrites the row.
     */
    @Query(
        "SELECT foodId, contributorName, contributorPhone, contributorAvatar FROM listings"
    )
    suspend fun contributorSnapshot(): List<ContributorSnapshot>

    /**
     * Removes own rows the server no longer returns after a complete `/api/me/listings`
     * pull. Only synced rows are touched, so queued writes survive.
     */
    @Query(
        """
        DELETE FROM listings
        WHERE contributorId = :contributorId
          AND foodId NOT IN (:foodIds)
          AND syncState = 'SYNCED'
        """
    )
    suspend fun deleteMissingOwned(contributorId: String, foodIds: List<String>)

    /** Rows with a queued write; a feed pull must not overwrite these. */
    @Query("SELECT * FROM listings WHERE syncState != 'SYNCED'")
    suspend fun pendingSyncRows(): List<ListingEntity>
}

/** Projection for [ListingDao.contributorSnapshot]. */
data class ContributorSnapshot(
    val foodId: String,
    val contributorName: String?,
    val contributorPhone: String?,
    val contributorAvatar: String?,
)
