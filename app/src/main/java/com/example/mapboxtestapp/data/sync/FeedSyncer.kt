package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.dao.ListingDao
import com.example.mapboxtestapp.data.local.dao.SyncStateDao
import com.example.mapboxtestapp.data.local.entity.ListingEntity
import com.example.mapboxtestapp.data.local.entity.SyncStateEntity
import com.example.mapboxtestapp.data.mapper.toEntity
import com.example.mapboxtestapp.data.model.OwnedListingsSummary
import com.example.mapboxtestapp.data.remote.FoodApi

/**
 * Pulls the Explore feed into Room and refreshes single listings on demand.
 *
 * Pages until `hasMore == false` (the backend caps `limit` at 100) and upserts the whole
 * batch. A complete, unfiltered pull also removes rows the server no longer returns;
 * filtered (search) pulls only upsert, because their absence proves nothing.
 *
 * Feed rows carry no `contributor` block (the API omits it there to keep the feed light),
 * so the merge below keeps the contact info already fetched by [fetchListing] instead of
 * wiping it on every refresh.
 *
 * When the backend exposes `updated_since` (workstream B1) this becomes a delta pull;
 * `SyncStateEntity.cursor` is already reserved for it.
 */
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

        // Only a complete, unfiltered pull can prove a listing was deleted server-side.
        // Rejected/cancelled owner listings are absent from the feed by design, so they are
        // never pruned here (the Donations tab still needs them).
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

    /**
     * `GET /api/foods/:id` plus its `contributor` block, written straight into the cache
     * so the open detail sheet picks up the real contact/verification data.
     *
     * @return the updated row, or `null` when the listing is gone (404) or malformed.
     */
    suspend fun fetchListing(foodId: String): ListingEntity? {
        val response = api.getFoodById(foodId)
        val entity = response.data?.toEntity() ?: return null

        listingDao.upsert(entity)
        return entity
    }

    /**
     * `GET /api/me/listings` into the cache: the owner's own listings, including rejected
     * and cancelled rows the Explore feed hides. Returns the server summary for the header
     * badges.
     */
    suspend fun pullMyListings(contributorId: String): OwnedListingsSummary {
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

        if (fetched.isNotEmpty()) {
            listingDao.upsertAll(mergeWithLocal(fetched))
        }

        // A complete own-listings pull also removes owner rows deleted server-side.
        if (!hasMore && contributorId.isNotBlank()) {
            listingDao.deleteMissingOwned(contributorId, fetched.map { it.foodId })
        }

        syncStateDao.upsert(
            SyncStateEntity(
                scope = SyncStateEntity.SCOPE_ME,
                lastSyncedAt = System.currentTimeMillis(),
            )
        )

        return summary ?: OwnedListingsSummary(total = fetched.size)
    }

    /**
     * Rows with queued writes (`PENDING_*`/`FAILED`) win over the server copy until the
     * outbox drains, otherwise a pull between "user changed the status" and "status was
     * pushed" would silently undo the change. Synced rows only keep the contact block,
     * which the feed payload does not contain.
     */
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
    }
}
