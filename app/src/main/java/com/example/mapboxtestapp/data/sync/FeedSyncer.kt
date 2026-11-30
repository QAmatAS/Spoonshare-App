package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.dao.ListingDao
import com.example.mapboxtestapp.data.local.dao.SyncStateDao
import com.example.mapboxtestapp.data.local.entity.ListingEntity
import com.example.mapboxtestapp.data.local.entity.SyncStateEntity
import com.example.mapboxtestapp.data.mapper.toEntity
import com.example.mapboxtestapp.data.mapper.toFoodItem
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.OwnedListingsSummary
import com.example.mapboxtestapp.data.remote.FoodApi
import com.example.mapboxtestapp.data.remote.dto.VerifyListingRequest

data class MyListingsSnapshot(
    val summary: OwnedListingsSummary,
    val listings: List<FoodItem>,
)

class FeedSyncer(
    private val api: FoodApi,
    private val listingDao: ListingDao,
    private val syncStateDao: SyncStateDao,
) {
    suspend fun pullFeed(query: String? = null): Int {
        val search = query?.trim()?.takeIf { it.isNotEmpty() }
        val fetched = mutableListOf<ListingEntity>()
        var page = 1
        var hasMore: Boolean

        do {
            val response = api.getFoods(
                query = search,
                page = page,
                limit = PAGE_SIZE,
            )

            fetched += response.data.orEmpty().mapNotNull { it.toEntity() }
            hasMore = response.hasMore == true
            page += 1
        } while (hasMore && page <= MAX_PAGES)

        if (fetched.isNotEmpty()) {
            listingDao.upsertAll(mergeWithLocal(fetched))
        }

        if (search == null && !hasMore && fetched.isNotEmpty()) {
            listingDao.deleteMissing(fetched.map { it.foodId })
        }

        syncStateDao.upsert(
            SyncStateEntity(
                scope = SyncStateEntity.SCOPE_FEED,
                lastSyncedAt = System.currentTimeMillis(),
            )
        )

        return fetched.size
    }

    suspend fun fetchListing(foodId: String): ListingEntity? {
        val response = api.getFoodById(foodId)
        val entity = response.data?.toEntity() ?: return null

        listingDao.upsert(entity)
        return entity
    }

    suspend fun pullMyListings(contributorId: String): MyListingsSnapshot {
        val fetched = mutableListOf<ListingEntity>()
        var summary: OwnedListingsSummary? = null
        var page = 1
        var hasMore: Boolean

        do {
            val response = api.getMyListings(page = page, limit = PAGE_SIZE)

            fetched += response.data.orEmpty().mapNotNull { it.toEntity() }
            response.summary?.let { dto ->
                summary = OwnedListingsSummary(
                    total = dto.total ?: 0,
                    pending = dto.pending ?: 0,
                    approved = dto.approved ?: 0,
                    rejected = dto.rejected ?: 0,
                )
            }
            hasMore = response.hasMore == true
            page += 1
        } while (hasMore && page <= MAX_PAGES)

        val merged = if (fetched.isNotEmpty()) {
            mergeWithLocal(fetched).also { listingDao.upsertAll(it) }
        } else {
            emptyList()
        }

        if (!hasMore && contributorId.isNotBlank()) {
            listingDao.deleteMissingOwned(contributorId, fetched.map { it.foodId })
        }

        syncStateDao.upsert(
            SyncStateEntity(
                scope = SyncStateEntity.SCOPE_ME,
                lastSyncedAt = System.currentTimeMillis(),
            )
        )

        val pendingLocal = listingDao.pendingSyncRows()
            .filter { it.contributorId == contributorId }

        val listings = (merged + pendingLocal)
            .distinctBy { it.foodId }
            .sortedByDescending { it.createdAt.orEmpty() }
            .map { it.toFoodItem() }

        return MyListingsSnapshot(
            summary = summary ?: OwnedListingsSummary(total = fetched.size),
            listings = listings,
        )
    }

    suspend fun fetchPendingListings(): List<FoodItem> {
        val fetched = mutableListOf<FoodItem>()
        var page = 1
        var hasMore: Boolean

        do {
            val response = api.getFoods(
                verificationStatus = PENDING_VERIFICATION,
                page = page,
                limit = PAGE_SIZE,
            )

            fetched += response.data.orEmpty().mapNotNull { it.toEntity()?.toFoodItem() }
            hasMore = response.hasMore == true
            page += 1
        } while (hasMore && page <= MAX_PAGES)

        return fetched
    }

    suspend fun verifyListing(
        foodId: String,
        approved: Boolean,
        rejectionReason: String? = null,
    ) {
        api.verifyFood(
            foodId = foodId,
            body = VerifyListingRequest(
                decision = if (approved) APPROVED_VERIFICATION else REJECTED_VERIFICATION,
                reason = rejectionReason
                    ?.trim()
                    ?.takeIf { !approved && it.isNotEmpty() },
            ),
        )
    }

    private suspend fun mergeWithLocal(
        fetched: List<ListingEntity>,
    ): List<ListingEntity> {
        val pending = listingDao.pendingSyncRows().associateBy { it.foodId }
        val existing = listingDao.contributorSnapshot().associateBy { it.foodId }

        return fetched.map { row ->
            pending[row.foodId]?.let { return@map it }

            val previous = existing[row.foodId] ?: return@map row
            if (row.contributorPhone != null) {
                row
            } else {
                row.copy(
                    contributorName = previous.contributorName,
                    contributorPhone = previous.contributorPhone,
                    contributorAvatar = previous.contributorAvatar,
                )
            }
        }
    }

    private companion object {
        const val PAGE_SIZE = 100
        const val MAX_PAGES = 20
        const val PENDING_VERIFICATION = "pending"
        const val APPROVED_VERIFICATION = "approved"
        const val REJECTED_VERIFICATION = "rejected"
    }
}
