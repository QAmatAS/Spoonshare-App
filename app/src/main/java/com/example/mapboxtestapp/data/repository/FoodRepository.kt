package com.example.mapboxtestapp.data.repository

import android.net.Uri
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.OwnedListingsSummary
import kotlinx.coroutines.flow.Flow

sealed interface FoodSyncResult {
    data class Success(val syncedCount: Int) : FoodSyncResult

    data class Error(val message: String) : FoodSyncResult
}

sealed interface MyListingsResult {
    data class Success(
        val summary: OwnedListingsSummary,
        val listings: List<FoodItem>,
    ) : MyListingsResult

    data class Error(val message: String) : MyListingsResult
}

sealed interface PendingListingsResult {
    data class Success(val listings: List<FoodItem>) : PendingListingsResult

    data class Error(val message: String) : PendingListingsResult
}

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

interface FoodRepository {
    fun observeListings(): Flow<List<FoodItem>>

    fun observeOwnedListings(contributorId: String): Flow<List<FoodItem>>

    suspend fun syncFeed(query: String? = null): FoodSyncResult

    suspend fun refreshListing(foodId: String): FoodSyncResult

    suspend fun lastSyncedAt(): Long?

    suspend fun syncMyListings(contributorId: String): MyListingsResult

    suspend fun fetchPendingListings(): PendingListingsResult

    suspend fun verifyListing(
        foodId: String,
        approved: Boolean,
        rejectionReason: String? = null,
    ): FoodSyncResult

    suspend fun createListing(draft: NewListingDraft, contributorId: String): FoodSyncResult

    suspend fun updateStatus(foodId: String, status: String): FoodSyncResult

    suspend fun updateListing(foodId: String, draft: NewListingDraft): FoodSyncResult

    suspend fun deleteListing(foodId: String): FoodSyncResult

    suspend fun retryListing(foodId: String): FoodSyncResult
}
