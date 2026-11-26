package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.PhotoStore
import com.example.mapboxtestapp.data.local.dao.ContributorSnapshot
import com.example.mapboxtestapp.data.local.dao.ListingDao
import com.example.mapboxtestapp.data.local.dao.OutboxDao
import com.example.mapboxtestapp.data.local.entity.ListingEntity
import com.example.mapboxtestapp.data.local.entity.OutboxEntity
import com.example.mapboxtestapp.data.mapper.toEntity
import com.example.mapboxtestapp.data.remote.FoodApi
import com.example.mapboxtestapp.data.remote.dto.CreateListingPayload
import com.example.mapboxtestapp.data.remote.dto.DataEnvelope
import com.example.mapboxtestapp.data.remote.dto.FoodDetailsPayload
import com.example.mapboxtestapp.data.remote.dto.FoodListingDto
import com.example.mapboxtestapp.data.remote.dto.FoodListResponse
import com.example.mapboxtestapp.data.remote.dto.FoodLocationPayload
import com.example.mapboxtestapp.data.remote.dto.CoordinatesPayload
import com.example.mapboxtestapp.data.remote.dto.StatusUpdateRequest
import com.example.mapboxtestapp.data.remote.dto.UpdateListingPayload
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

/**
 * Covers the outbox state machine: successful create/delete, `409` idempotency, and a
 * terminal validation error.
 */
class OutboxProcessorTest {

    private val gson = Gson()

    private fun listing(foodId: String) = ListingEntity(
        foodId = foodId,
        contributorId = "usr_01",
        title = "Nasi Box",
        description = "",
        category = "Makanan Berat",
        dietaryTags = emptyList(),
        quantityPortions = 2,
        quantityUnit = "kotak",
        expiryTimestamp = "2026-12-01T12:00:00.000Z",
        photoUrls = emptyList(),
        locationName = "Kantin",
        addressText = "",
        latitude = -7.95,
        longitude = 112.61,
        pickupNotes = "",
        externalMapUrl = "",
        status = "available",
        verificationStatus = "pending",
        rejectionReason = null,
        createdAt = null,
        updatedAt = null,
        contributorName = null,
        contributorPhone = null,
        contributorAvatar = null,
        localPhotoUris = listOf("/tmp/photo1.jpg"),
        syncState = ListingEntity.PENDING_CREATE,
    )

    private fun createPayload(foodId: String) = CreateListingPayload(
        foodId = foodId,
        foodDetails = FoodDetailsPayload(
            title = "Nasi Box",
            category = "Makanan Berat",
            quantityPortions = 2,
            quantityUnit = "kotak",
            expiryTimestamp = "2026-12-01T12:00:00.000Z",
        ),
        location = FoodLocationPayload(
            locationName = "Kantin",
            coordinates = CoordinatesPayload(-7.95, 112.61),
        ),
    )

    private fun serverListing(foodId: String): FoodListingDto = FoodListingDto(
        foodId = foodId,
        contributorId = "usr_01",
        verificationStatus = "pending",
        foodDetails = com.example.mapboxtestapp.data.remote.dto.FoodDetailsDto(
            title = "Nasi Box",
            category = "Makanan Berat",
            quantityPortions = 2,
            quantityUnit = "kotak",
            expiryTimestamp = "2026-12-01T12:00:00.000Z",
            photoUrls = listOf("/uploads/foods/Image_$foodId.jpg"),
        ),
        location = com.example.mapboxtestapp.data.remote.dto.FoodLocationDto(
            locationName = "Kantin",
            coordinates = com.example.mapboxtestapp.data.remote.dto.CoordinatesDto(-7.95, 112.61),
        ),
        status = "available",
    )

    @Test
    fun `create uploads photos then marks the listing synced`() = runBlocking {
        val listingDao = FakeListingDao(listing("food_a"))
        val outboxDao = FakeOutboxDao(
            OutboxEntity(
                foodId = "food_a",
                operation = OutboxEntity.CREATE,
                payloadJson = gson.toJson(createPayload("food_a")),
            )
        )
        val photos = FakePhotoStore()
        val api = FakeFoodApi(createResponse = serverListing("food_a"))

        val processor = OutboxProcessor(api, listingDao, outboxDao, photos, gson)
        processor.flush()

        val saved = listingDao.saved.last()
        assertEquals(ListingEntity.SYNCED, saved.syncState)
        assertTrue(saved.localPhotoUris.isEmpty())
        assertEquals(1, saved.photoUrls.size)
        assertEquals(0, outboxDao.entries.size)
        assertEquals(listOf("/tmp/photo1.jpg"), photos.deleted)
        assertEquals(1, api.createCalls)
    }

    @Test
    fun `409 on create is treated as already synced`() = runBlocking {
        val listingDao = FakeListingDao(listing("food_b"))
        val outboxDao = FakeOutboxDao(
            OutboxEntity(
                foodId = "food_b",
                operation = OutboxEntity.CREATE,
                payloadJson = gson.toJson(createPayload("food_b")),
            )
        )
        val photos = FakePhotoStore()
        val api = FakeFoodApi(createError = httpError(409))

        OutboxProcessor(api, listingDao, outboxDao, photos, gson).flush()

        assertEquals(ListingEntity.SYNCED, listingDao.saved.last().syncState)
        assertEquals(0, outboxDao.entries.size)
        assertEquals(listOf("/tmp/photo1.jpg"), photos.deleted)
    }

    @Test
    fun `illegal status transition marks the row and listing failed`() = runBlocking {
        val listingDao = FakeListingDao(listing("food_c"))
        val outboxDao = FakeOutboxDao(
            OutboxEntity(
                foodId = "food_c",
                operation = OutboxEntity.STATUS,
                payloadJson = "reserved",
            )
        )
        val api = FakeFoodApi(statusError = httpError(400))

        OutboxProcessor(api, listingDao, outboxDao, FakePhotoStore(), gson).flush()

        assertEquals(1, outboxDao.entries.size)
        assertTrue(outboxDao.entries.single().lastError != null)
        assertEquals(ListingEntity.FAILED, listingDao.saved.last().syncState)
    }

    @Test
    fun `delete of an already missing listing clears the cache`() = runBlocking {
        val listingDao = FakeListingDao(listing("food_d"))
        val outboxDao = FakeOutboxDao(
            OutboxEntity(
                foodId = "food_d",
                operation = OutboxEntity.DELETE,
                payloadJson = "{}",
            )
        )
        val api = FakeFoodApi(deleteResponse = Response.error(404, "".toResponseBody()))

        OutboxProcessor(api, listingDao, outboxDao, FakePhotoStore(), gson).flush()

        assertNull(listingDao.findById("food_d"))
        assertEquals(0, outboxDao.entries.size)
    }

    private fun httpError(code: Int) = HttpException(Response.error<Any>(code, "{}".toResponseBody()))

    // --- fakes ---------------------------------------------------------------

    private class FakePhotoStore : PhotoStore {
        val deleted = mutableListOf<String>()

        override fun importPhotos(uris: List<android.net.Uri>, foodId: String): List<String> =
            emptyList()

        override fun delete(paths: List<String>) {
            deleted += paths
        }
    }

    private class FakeOutboxDao(vararg initial: OutboxEntity) : OutboxDao {
        val entries = initial.toMutableList()

        override suspend fun insert(entry: OutboxEntity): Long {
            entries += entry
            return entry.id
        }

        override suspend fun update(entry: OutboxEntity) {
            val index = entries.indexOfFirst { it.id == entry.id }
            if (index >= 0) entries[index] = entry
        }

        override suspend fun delete(entry: OutboxEntity) {
            entries.removeAll { it.id == entry.id }
        }

        override suspend fun pending(): List<OutboxEntity> = entries.toList()

        override fun observeAll(): Flow<List<OutboxEntity>> = flowOf(entries)

        override suspend fun pendingFor(foodId: String): List<OutboxEntity> =
            entries.filter { it.foodId == foodId }

        override suspend fun count(): Int = entries.size

        override suspend fun clear() = entries.clear()
    }

    private class FakeListingDao(private var current: ListingEntity?) : ListingDao {
        val saved = mutableListOf<ListingEntity>()

        override fun observeAll(): Flow<List<ListingEntity>> =
            flowOf(listOfNotNull(current))

        override fun observeById(foodId: String): Flow<ListingEntity?> =
            flowOf(current?.takeIf { it.foodId == foodId })

        override fun observeOwned(contributorId: String): Flow<List<ListingEntity>> =
            flowOf(listOfNotNull(current).filter { it.contributorId == contributorId })

        override suspend fun findById(foodId: String): ListingEntity? =
            current?.takeIf { it.foodId == foodId }

        override suspend fun upsertAll(listings: List<ListingEntity>) {
            saved += listings
            current = listings.firstOrNull() ?: current
        }

        override suspend fun upsert(listing: ListingEntity) {
            saved += listing
            current = listing
        }

        override suspend fun deleteMissing(foodIds: List<String>) = Unit

        override suspend fun clear() {
            current = null
        }

        override suspend fun deleteById(foodId: String) {
            if (current?.foodId == foodId) current = null
        }

        override suspend fun count(): Int = if (current == null) 0 else 1

        override suspend fun contributorSnapshot(): List<ContributorSnapshot> = emptyList()

        override suspend fun pendingSyncRows(): List<ListingEntity> = emptyList()

        override suspend fun deleteMissingOwned(contributorId: String, foodIds: List<String>) = Unit
    }

    private class FakeFoodApi(
        private val createResponse: FoodListingDto? = null,
        private val createError: HttpException? = null,
        private val statusError: HttpException? = null,
        private val deleteResponse: Response<ResponseBody>? = null,
    ) : FoodApi {
        var createCalls = 0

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
        ): FoodListResponse = FoodListResponse()

        override suspend fun getFoodById(foodId: String): DataEnvelope<FoodListingDto> =
            DataEnvelope()

        override suspend fun getNewListings(
            latitude: Double,
            longitude: Double,
            radiusKm: Double,
            since: String?,
        ): com.example.mapboxtestapp.data.remote.dto.NewListingsResponse =
            com.example.mapboxtestapp.data.remote.dto.NewListingsResponse()

        override suspend fun getMyListings(
            verificationStatus: String?,
            status: String?,
            page: Int,
            limit: Int,
        ): com.example.mapboxtestapp.data.remote.dto.MyListingsResponse =
            com.example.mapboxtestapp.data.remote.dto.MyListingsResponse()

        override suspend fun createFood(
            data: RequestBody,
            photos: List<MultipartBody.Part>,
        ): DataEnvelope<FoodListingDto> {
            createCalls += 1
            createError?.let { throw it }
            return DataEnvelope(createResponse)
        }

        override suspend fun updateFood(
            foodId: String,
            body: UpdateListingPayload,
        ): DataEnvelope<FoodListingDto> = DataEnvelope()

        override suspend fun updateFoodStatus(
            foodId: String,
            body: StatusUpdateRequest,
        ): DataEnvelope<FoodListingDto> {
            statusError?.let { throw it }
            return DataEnvelope()
        }

        override suspend fun verifyFood(
            foodId: String,
            body: com.example.mapboxtestapp.data.remote.dto.VerifyListingRequest,
        ): DataEnvelope<FoodListingDto> = DataEnvelope()

        override suspend fun deleteFood(foodId: String): Response<ResponseBody> =
            deleteResponse ?: Response.success(null)
    }
}
