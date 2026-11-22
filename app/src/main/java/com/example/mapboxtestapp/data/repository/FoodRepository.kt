package com.example.mapboxtestapp.data.repository

import android.net.Uri
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.OwnedListingsSummary
import kotlinx.coroutines.flow.Flow

/**
 * Outcome of a network sync attempt. The UI never renders this directly: reads come from
 * the local database, and this only tells the screen whether to show an error/retry hint.
 */
sealed interface FoodSyncResult {
    data class Success(val syncedCount: Int) : FoodSyncResult

    data class Error(val message: String) : FoodSyncResult
}

/** Result of refreshing the owner's listings (`GET /api/me/listings`). */
sealed interface MyListingsResult {
    data class Success(val summary: OwnedListingsSummary) : MyListingsResult

    data class Error(val message: String) : MyListingsResult
}

/**
 * Everything the Contribute form collects before a listing exists locally.
 *
 * @property portions / @property unit map to `quantity_portions` + `quantity_unit`.
 * @property expiryHours converted to an absolute UTC timestamp when the draft is saved.
 * @property photoUris content URIs from the photo picker; copied into app storage on save.
 */
data class NewListingDraft(
    val title: String,
    val description: String,
    val category: String,
    val portions: Int,
    val unit: String,
    val locationName: String,
    val address: String,
    val pickupNotes: String,
    val latitude: Double,
    val longitude: Double,
    val expiryHours: Int,
    val photoUris: List<Uri> = emptyList(),
)

/**
 * Repository for the food feed and the user's own writes.
 *
 * Reads are always local (Room); writes update Room optimistically and are queued in the
 * outbox, which the sync engine drains to the API.
 */
interface FoodRepository {

    /** Cached listings, newest first, as a stream for the map and the sheet. */
    fun observeListings(): Flow<List<FoodItem>>

    /** The signed-in user's own listings (Donations tab), including rejected ones. */
    fun observeOwnedListings(contributorId: String): Flow<List<FoodItem>>

    /** Pulls the feed (all pages) into the cache; optionally a server-side text search. */
    suspend fun syncFeed(query: String? = null): FoodSyncResult

    /**
     * Refreshes one listing from `GET /api/foods/:id` (contributor contact and
     * verification data) and updates the cache. Failures are non-fatal: the cached row
     * stays visible.
     */
    suspend fun refreshListing(foodId: String): FoodSyncResult

    /** Epoch millis of the last successful pull, or `null` when never synced. */
    suspend fun lastSyncedAt(): Long?

    /** Refreshes the owner's listings and their verification summary. */
    suspend fun syncMyListings(contributorId: String): MyListingsResult

    // --- offline writes ----------------------------------------------------

    /**
     * Saves the draft locally with a client-generated `food_id` and queues the upload.
     * Returns success as soon as the local row exists, even when offline.
     */
    suspend fun createListing(draft: NewListingDraft, contributorId: String): FoodSyncResult

    /** Optimistically changes the availability mark and queues `PATCH /:id/status`. */
    suspend fun updateStatus(foodId: String, status: String): FoodSyncResult

    /**
     * Updates the listing content optimistically and queues `PATCH /:id`.
     * Coordinates and photos are kept from the existing listing.
     */
    suspend fun updateListing(foodId: String, draft: NewListingDraft): FoodSyncResult

    /** Marks the listing for deletion and queues `DELETE /:id`. */
    suspend fun deleteListing(foodId: String): FoodSyncResult

    /** Clears the failed marker on queued writes so the scheduler tries them again. */
    suspend fun retryListing(foodId: String): FoodSyncResult
}
