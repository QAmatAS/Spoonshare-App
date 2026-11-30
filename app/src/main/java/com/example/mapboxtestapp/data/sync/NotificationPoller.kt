package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.dao.NotificationLogDao
import com.example.mapboxtestapp.data.local.dao.SyncStateDao
import com.example.mapboxtestapp.data.local.entity.NotificationLogEntity
import com.example.mapboxtestapp.data.local.entity.SyncStateEntity
import com.example.mapboxtestapp.data.remote.FoodApi
import com.example.mapboxtestapp.data.remote.dto.NewListingItemDto
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class NotificationPreview(
    val foodId: String,
    val title: String,
    val portionText: String,
    val createdAt: String?,
)

data class NotificationPollResult(
    val cursor: String?,
    val items: List<NotificationPreview>,
    val isBaseline: Boolean,
)

class NotificationPoller(
    private val api: FoodApi,
    private val syncStateDao: SyncStateDao,
    private val notificationLogDao: NotificationLogDao,
) {
    private val mutex = Mutex()

    suspend fun pollAndCommit(
        latitude: Double,
        longitude: Double,
        radiusKm: Int,
        onItems: suspend (List<NotificationPreview>) -> Unit = {},
    ): NotificationPollResult = mutex.withLock {
        val result = poll(latitude, longitude, radiusKm)
        onItems(result.items)
        commit(result.cursor, result.items.map { it.foodId })
        result
    }

    suspend fun poll(
        latitude: Double,
        longitude: Double,
        radiusKm: Int,
    ): NotificationPollResult {
        val previousCursor = syncStateDao.get(SyncStateEntity.SCOPE_NOTIFICATIONS)?.cursor
        val response = api.getNewListings(
            latitude = latitude,
            longitude = longitude,
            radiusKm = radiusKm.toDouble(),
            since = previousCursor,
        )
        val serverTime = response.serverTime
            ?: throw IllegalStateException("Respons /api/foods/new tidak berisi server_time")

        val unseen = response.items.orEmpty()
            .mapNotNull { it.toPreview() }
            .distinctBy { it.foodId }
            .filterNot { notificationLogDao.isNotified(it.foodId) }

        return NotificationPollResult(
            cursor = serverTime,
            items = if (previousCursor == null) emptyList() else unseen,
            isBaseline = previousCursor == null,
        )
    }

    suspend fun commit(cursor: String?, foodIds: List<String>) {
        val now = System.currentTimeMillis()

        if (cursor != null) {
            syncStateDao.upsert(
                SyncStateEntity(
                    scope = SyncStateEntity.SCOPE_NOTIFICATIONS,
                    lastSyncedAt = now,
                    cursor = cursor,
                )
            )
        }

        foodIds.forEach { foodId ->
            notificationLogDao.markNotified(NotificationLogEntity(foodId, now))
        }

        notificationLogDao.pruneBefore(now - LOG_RETENTION_MS)
    }

    private fun NewListingItemDto.toPreview(): NotificationPreview? {
        val id = foodId ?: return null
        val name = title ?: foodDetails?.title ?: return null
        val portions = quantityPortions ?: foodDetails?.quantityPortions ?: 1
        val unit = quantityUnit?.takeIf { it.isNotBlank() }
            ?: foodDetails?.quantityUnit?.takeIf { it.isNotBlank() }
            ?: "porsi"

        return NotificationPreview(
            foodId = id,
            title = name,
            portionText = "$portions $unit",
            createdAt = createdAt,
        )
    }

    private companion object {
        const val LOG_RETENTION_MS = 30L * 24 * 60 * 60 * 1000
    }
}
