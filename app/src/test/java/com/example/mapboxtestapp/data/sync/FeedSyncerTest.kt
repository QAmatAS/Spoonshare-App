package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.dao.ContributorSnapshot
import com.example.mapboxtestapp.data.local.dao.ListingDao
import com.example.mapboxtestapp.data.local.dao.SyncStateDao
import com.example.mapboxtestapp.data.local.entity.ListingEntity
import com.example.mapboxtestapp.data.local.entity.SyncStateEntity
import com.example.mapboxtestapp.data.mapper.toEntity
import com.example.mapboxtestapp.data.remote.FoodApi
import com.example.mapboxtestapp.data.remote.dto.DataEnvelope
import com.example.mapboxtestapp.data.remote.dto.FoodListingDto
import com.example.mapboxtestapp.data.remote.dto.FoodListResponse
import com.example.mapboxtestapp.data.remote.dto.MyListingsResponse
import com.example.mapboxtestapp.data.remote.dto.MyListingsSummaryDto
import com.example.mapboxtestapp.data.remote.dto.NewListingsResponse
import com.example.mapboxtestapp.data.remote.dto.VerificationDetailsDto
import com.example.mapboxtestapp.data.remote.dto.VerifyListingRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Verifies that the contributor contact block fetched from `GET /api/foods/:id` survives
 * the lighter feed pulls, which omit `contributor` entirely.
 */
class FeedSyncerTest {

    @Test
    fun `feed pull keeps previously fetched contributor contact`() = runBlocking {
        val dao = FakeListingDao(
            snapshot = listOf(
                ContributorSnapshot(
                    foodId = "food_01",
                    contributorName = "Maya Lin",
                    contributorPhone = "+6281234567890",
                    contributorAvatar = "",
                )
            )
        )
        val api = FakeFoodApi(feed = listOf(feedListing("food_01")))
        val syncer = FeedSyncer(api, dao, FakeSyncStateDao())

        syncer.pullFeed()

        val saved = dao.saved.single()
        assertEquals("Maya Lin", saved.contributorName)
        assertEquals("+6281234567890", saved.contributorPhone)
    }

    @Test
    fun `detail fetch stores the contributor block`() = runBlocking {
        val dao = FakeListingDao()
        val api = FakeFoodApi(detail = detailListing("food_02"))
        val syncer = FeedSyncer(api, dao, FakeSyncStateDao())

        val entity = syncer.fetchListing("food_02")

        assertEquals("+628111222333", entity?.contributorPhone)
        assertEquals("+628111222333", dao.saved.single().contributorPhone)
        assertEquals("Budi", dao.saved.single().contributorName)
    }

    @Test
    fun `missing detail returns null and writes nothing`() = runBlocking {
        val dao = FakeListingDao()
        val syncer = FeedSyncer(FakeFoodApi(detail = null), dao, FakeSyncStateDao())

        assertNull(syncer.fetchListing("food_missing"))
        assertEquals(0, dao.saved.size)
    }

    @Test
    fun `feed pull does not overwrite a listing with a queued write`() = runBlocking {
        val local = feedListing("food_03").toEntity()!!.copy(
            title = "Judul lokal",
            status = "reserved",
            syncState = ListingEntity.PENDING_STATUS,
        )
        val dao = FakeListingDao(pending = listOf(local))
        val api = FakeFoodApi(feed = listOf(feedListing("food_03")))
        val syncer = FeedSyncer(api, dao, FakeSyncStateDao())

        syncer.pullFeed()

        assertEquals("Judul lokal", dao.saved.single().title)
        assertEquals("reserved", dao.saved.single().status)
        assertEquals(ListingEntity.PENDING_STATUS, dao.saved.single().syncState)
    }

    @Test
    fun `my listings pull stores rejected rows and returns the summary`() = runBlocking {
        val dao = FakeListingDao()
        val rejected = feedListing("food_r").copy(
            verificationStatus = "rejected",
            verificationDetails = VerificationDetailsDto(rejectionReason = "Foto tidak jelas"),
        )
        val api = FakeFoodApi(
            myListings = MyListingsResponse(
                summary = MyListingsSummaryDto(total = 1, rejected = 1),
                hasMore = false,
                data = listOf(rejected),
            )
        )

        val snapshot = FeedSyncer(api, dao, FakeSyncStateDao()).pullMyListings("usr_01")

        assertEquals(1, snapshot.summary.rejected)
        assertEquals(1, snapshot.listings.size)
        assertEquals("food_r", snapshot.listings.single().id)
        assertEquals("rejected", snapshot.listings.single().verificationStatus)
        assertEquals("rejected", dao.saved.single().verificationStatus)
        assertEquals("Foto tidak jelas", dao.saved.single().rejectionReason)
    }

    @Test
    fun `my listings snapshot includes queued local rows`() = runBlocking {
        val local = feedListing("food_pending").toEntity()!!.copy(
            title = "Belum tersinkron",
            syncState = ListingEntity.PENDING_CREATE,
        )
        val dao = FakeListingDao(pending = listOf(local))
        val api = FakeFoodApi(
            myListings = MyListingsResponse(
                summary = MyListingsSummaryDto(total = 1, pending = 1),
                hasMore = false,
                data = emptyList(),
            )
        )

        val snapshot = FeedSyncer(api, dao, FakeSyncStateDao()).pullMyListings("usr_01")

        assertEquals(1, snapshot.listings.size)
        assertEquals("food_pending", snapshot.listings.single().id)
        assertEquals("Belum tersinkron", snapshot.listings.single().title)
        assertEquals(ListingEntity.PENDING_CREATE, snapshot.listings.single().syncState)
    }

    @Test
    fun `pending listings request filters by verification status`() = runBlocking {
        val api = FakeFoodApi(feed = listOf(feedListing("food_pending")))
        val syncer = FeedSyncer(api, FakeListingDao(), FakeSyncStateDao())

        val listings = syncer.fetchPendingListings()

        assertEquals("pending", api.lastVerificationStatus)
        assertEquals(1, listings.size)
        assertEquals("food_pending", listings.single().id)
    }

    @Test
    fun `verify listing sends the admin decision and reason`() = runBlocking {
        val api = FakeFoodApi(feed = listOf(feedListing("food_verify")))
        val syncer = FeedSyncer(api, FakeListingDao(), FakeSyncStateDao())

        syncer.verifyListing("food_verify", approved = false, rejectionReason = "Foto tidak jelas")

        val (foodId, body) = api.verifyRequests.single()
        assertEquals("food_verify", foodId)
        assertEquals("rejected", body.decision)
        assertEquals("Foto tidak jelas", body.reason)
    }

    // --- fakes ---------------------------------------------------------------

    private fun feedListing(id: String) = FoodListingDto(
        foodId = id,
        contributorId = "usr_01",
        createdAt = "2026-11-22T04:00:00.000Z",
        updatedAt = "2026-11-22T04:00:00.000Z",
        verificationStatus = "approved",
        foodDetails = com.example.mapboxtestapp.data.remote.dto.FoodDetailsDto(
            title = "Nasi Box",
            category = "Makanan Berat",
            quantityPortions = 3,
            quantityUnit = "kotak",
            expiryTimestamp = "2026-11-23T04:00:00.000Z",
            photoUrls = emptyList(),
        ),
        location = com.example.mapboxtestapp.data.remote.dto.FoodLocationDto(
            locationName = "Kantin",
            coordinates = com.example.mapboxtestapp.data.remote.dto.CoordinatesDto(-7.95, 112.61),
        ),
        status = "available",
        contributor = null,
    )

    private fun detailListing(id: String) = feedListing(id).copy(
        contributor = com.example.mapboxtestapp.data.remote.dto.ContributorDto(
            userId = "usr_01",
            displayName = "Budi",
            avatarUrl = "",
            phone = "+628111222333",
        )
    )

    private class FakeFoodApi(
        private val feed: List<FoodListingDto> = emptyList(),
        private val detail: FoodListingDto? = null,
        private val myListings: MyListingsResponse? = null,
    ) : FoodApi {
        var lastVerificationStatus: String? = null
        val verifyRequests = mutableListOf<Pair<String, VerifyListingRequest>>()

        override suspend fun getFoods(
            query: String?,
            category: String?,
            status: String?,
            verificationStatus: String?,
            latitude: Double?,
            longitude: Double?,
            radiusKm: Double?,
            page: Int,
            limit: Int,
        ): FoodListResponse {
            lastVerificationStatus = verificationStatus
            return FoodListResponse(
                count = feed.size,
                total = feed.size,
                page = 1,
                limit = limit,
                hasMore = false,
                data = feed,
            )
        }

        override suspend fun getFoodById(foodId: String): DataEnvelope<FoodListingDto> {
            val listing = detail?.takeIf { it.foodId == foodId }
            return DataEnvelope(listing)
        }

        override suspend fun getNewListings(
            latitude: Double,
            longitude: Double,
            radiusKm: Double,
            since: String?,
        ): NewListingsResponse = NewListingsResponse()

        override suspend fun getMyListings(
            verificationStatus: String?,
            status: String?,
            page: Int,
            limit: Int,
        ): com.example.mapboxtestapp.data.remote.dto.MyListingsResponse =
            myListings ?: com.example.mapboxtestapp.data.remote.dto.MyListingsResponse()

        override suspend fun createFood(
            data: okhttp3.RequestBody,
            photos: List<okhttp3.MultipartBody.Part>,
        ): DataEnvelope<FoodListingDto> = error("not used")

        override suspend fun updateFood(
            foodId: String,
            body: com.example.mapboxtestapp.data.remote.dto.UpdateListingPayload,
        ): DataEnvelope<FoodListingDto> = error("not used")

        override suspend fun updateFoodStatus(
            foodId: String,
            body: com.example.mapboxtestapp.data.remote.dto.StatusUpdateRequest,
        ): DataEnvelope<FoodListingDto> = error("not used")

        override suspend fun verifyFood(
            foodId: String,
            body: VerifyListingRequest,
        ): DataEnvelope<FoodListingDto> {
            verifyRequests += foodId to body
            return DataEnvelope(detail ?: feed.firstOrNull())
        }

        override suspend fun deleteFood(
            foodId: String,
        ): retrofit2.Response<okhttp3.ResponseBody> = error("not used")
    }

    private class FakeSyncStateDao : SyncStateDao {
        private val states = mutableMapOf<String, SyncStateEntity>()

        override suspend fun upsert(state: SyncStateEntity) {
            states[state.scope] = state
        }

        override suspend fun get(scope: String): SyncStateEntity? = states[scope]

        override fun observe(scope: String): Flow<SyncStateEntity?> = flowOf(states[scope])

        override suspend fun clear() = states.clear()
    }

    private class FakeListingDao(
        private val snapshot: List<ContributorSnapshot> = emptyList(),
        private val pending: List<ListingEntity> = emptyList(),
    ) : ListingDao {
        val saved = mutableListOf<ListingEntity>()

        override fun observeAll(): Flow<List<ListingEntity>> = flowOf(saved)

        override fun observeById(foodId: String): Flow<ListingEntity?> =
            flowOf(saved.firstOrNull { it.foodId == foodId })

        override fun observeOwned(contributorId: String): Flow<List<ListingEntity>> =
            flowOf(saved.filter { it.contributorId == contributorId })

        override suspend fun findById(foodId: String): ListingEntity? =
            saved.firstOrNull { it.foodId == foodId }

        override suspend fun upsertAll(listings: List<ListingEntity>) {
            saved += listings
        }

        override suspend fun upsert(listing: ListingEntity) {
            saved += listing
        }

        override suspend fun deleteMissing(foodIds: List<String>) = Unit

        override suspend fun deleteById(foodId: String) {
            saved.removeAll { it.foodId == foodId }
        }

        override suspend fun clear() = saved.clear()

        override suspend fun count(): Int = saved.size

        override suspend fun contributorSnapshot(): List<ContributorSnapshot> = snapshot

        override suspend fun pendingSyncRows(): List<ListingEntity> = pending

        override suspend fun deleteMissingOwned(contributorId: String, foodIds: List<String>) = Unit
    }
}
