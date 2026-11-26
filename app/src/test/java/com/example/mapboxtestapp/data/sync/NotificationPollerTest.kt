package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.dao.NotificationLogDao
import com.example.mapboxtestapp.data.local.dao.SyncStateDao
import com.example.mapboxtestapp.data.local.entity.NotificationLogEntity
import com.example.mapboxtestapp.data.local.entity.SyncStateEntity
import com.example.mapboxtestapp.data.remote.FoodApi
import com.example.mapboxtestapp.data.remote.dto.DataEnvelope
import com.example.mapboxtestapp.data.remote.dto.FoodListingDto
import com.example.mapboxtestapp.data.remote.dto.FoodListResponse
import com.example.mapboxtestapp.data.remote.dto.MyListingsResponse
import com.example.mapboxtestapp.data.remote.dto.NewListingItemDto
import com.example.mapboxtestapp.data.remote.dto.NewListingsResponse
import com.example.mapboxtestapp.data.remote.dto.StatusUpdateRequest
import com.example.mapboxtestapp.data.remote.dto.UpdateListingPayload
import com.example.mapboxtestapp.data.remote.dto.VerifyListingRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class NotificationPollerTest {

    @Test
    fun `first poll only primes the cursor and returns no items`() = runBlocking {
        val syncState = FakeSyncStateDao()
        val log = FakeNotificationLogDao()
        val poller = NotificationPoller(
            api = FakeFoodApi(
                response = NewListingsResponse(
                    serverTime = "2026-11-26T10:00:00.000Z",
                    items = listOf(preview("food_a")),
                )
            ),
            syncStateDao = syncState,
            notificationLogDao = log,
        )

        val result = poller.poll(-7.978, 112.634, 10)
        poller.commit(result.cursor, result.items.map { it.foodId })

        assertTrue(result.isBaseline)
        assertEquals(0, result.items.size)
        assertEquals("2026-11-26T10:00:00.000Z", syncState.states[SyncStateEntity.SCOPE_NOTIFICATIONS]?.cursor)
        assertEquals(0, log.entries.size)
    }

    @Test
    fun `subsequent poll returns unseen listings with portion text`() = runBlocking {
        val syncState = FakeSyncStateDao().apply {
            states[SyncStateEntity.SCOPE_NOTIFICATIONS] = SyncStateEntity(
                scope = SyncStateEntity.SCOPE_NOTIFICATIONS,
                lastSyncedAt = 1,
                cursor = "2026-11-26T09:00:00.000Z",
            )
        }
        val log = FakeNotificationLogDao()
        log.markNotified(NotificationLogEntity("food_seen", 1))

        val poller = NotificationPoller(
            api = FakeFoodApi(
                response = NewListingsResponse(
                    serverTime = "2026-11-26T10:00:00.000Z",
                    items = listOf(preview("food_seen"), preview("food_new")),
                )
            ),
            syncStateDao = syncState,
            notificationLogDao = log,
        )

        val result = poller.poll(-7.978, 112.634, 10)

        assertEquals(false, result.isBaseline)
        assertEquals(1, result.items.size)
        assertEquals("food_new", result.items.single().foodId)
        assertEquals("3 porsi", result.items.single().portionText)
    }

    @Test
    fun `commit marks ids so the next poll does not return them again`() = runBlocking {
        val syncState = FakeSyncStateDao().apply {
            states[SyncStateEntity.SCOPE_NOTIFICATIONS] = SyncStateEntity(
                scope = SyncStateEntity.SCOPE_NOTIFICATIONS,
                lastSyncedAt = 1,
                cursor = "2026-11-26T09:00:00.000Z",
            )
        }
        val log = FakeNotificationLogDao()
        val api = FakeFoodApi(
            response = NewListingsResponse(
                serverTime = "2026-11-26T10:00:00.000Z",
                items = listOf(preview("food_new")),
            )
        )
        val poller = NotificationPoller(api, syncState, log)

        val first = poller.poll(-7.978, 112.634, 10)
        poller.commit(first.cursor, first.items.map { it.foodId })
        val second = poller.poll(-7.978, 112.634, 10)

        assertEquals(1, first.items.size)
        assertEquals(0, second.items.size)
        assertTrue(log.entries.containsKey("food_new"))
    }

    @Test
    fun `api failure leaves cursor and dedupe log untouched`() = runBlocking {
        val oldCursor = "2026-11-26T09:00:00.000Z"
        val syncState = FakeSyncStateDao().apply {
            states[SyncStateEntity.SCOPE_NOTIFICATIONS] = SyncStateEntity(
                scope = SyncStateEntity.SCOPE_NOTIFICATIONS,
                lastSyncedAt = 1,
                cursor = oldCursor,
            )
        }
        val log = FakeNotificationLogDao()
        val poller = NotificationPoller(
            api = FakeFoodApi(error = IOException("offline")),
            syncStateDao = syncState,
            notificationLogDao = log,
        )

        assertThrows(IOException::class.java) {
            runBlocking { poller.poll(-7.978, 112.634, 10) }
        }

        assertEquals(oldCursor, syncState.states[SyncStateEntity.SCOPE_NOTIFICATIONS]?.cursor)
        assertEquals(0, log.entries.size)
    }

    private fun preview(id: String) = NewListingItemDto(
        foodId = id,
        title = "Nasi Kotak $id",
        quantityPortions = 3,
        quantityUnit = "porsi",
        createdAt = "2026-11-26T09:30:00.000Z",
    )

    private class FakeFoodApi(
        private val response: NewListingsResponse = NewListingsResponse(),
        private val error: Exception? = null,
    ) : FoodApi {
        override suspend fun getNewListings(
            latitude: Double,
            longitude: Double,
            radiusKm: Double,
            since: String?,
        ): NewListingsResponse {
            error?.let { throw it }
            return response
        }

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
        ): FoodListResponse = error("not used")

        override suspend fun getFoodById(foodId: String): DataEnvelope<FoodListingDto> =
            error("not used")

        override suspend fun getMyListings(
            verificationStatus: String?,
            status: String?,
            page: Int,
            limit: Int,
        ): MyListingsResponse = error("not used")

        override suspend fun createFood(
            data: RequestBody,
            photos: List<MultipartBody.Part>,
        ): DataEnvelope<FoodListingDto> = error("not used")

        override suspend fun updateFood(
            foodId: String,
            body: UpdateListingPayload,
        ): DataEnvelope<FoodListingDto> = error("not used")

        override suspend fun updateFoodStatus(
            foodId: String,
            body: StatusUpdateRequest,
        ): DataEnvelope<FoodListingDto> = error("not used")

        override suspend fun verifyFood(
            foodId: String,
            body: VerifyListingRequest,
        ): DataEnvelope<FoodListingDto> = error("not used")

        override suspend fun deleteFood(foodId: String): Response<ResponseBody> = error("not used")
    }

    private class FakeSyncStateDao : SyncStateDao {
        val states = mutableMapOf<String, SyncStateEntity>()

        override suspend fun upsert(state: SyncStateEntity) {
            states[state.scope] = state
        }

        override suspend fun get(scope: String): SyncStateEntity? = states[scope]

        override fun observe(scope: String): Flow<SyncStateEntity?> = flowOf(states[scope])

        override suspend fun clear() = states.clear()
    }

    private class FakeNotificationLogDao : NotificationLogDao {
        val entries = mutableMapOf<String, NotificationLogEntity>()

        override suspend fun isNotified(foodId: String): Boolean = entries.containsKey(foodId)

        override suspend fun markNotified(entry: NotificationLogEntity) {
            entries[entry.foodId] = entry
        }

        override suspend fun pruneBefore(cutoff: Long) {
            entries.values.removeAll { it.notifiedAt < cutoff }
        }

        override suspend fun clear() = entries.clear()

        override suspend fun count(): Int = entries.size
    }
}
