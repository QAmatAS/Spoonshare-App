package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.PhotoStore
import com.example.mapboxtestapp.data.local.dao.ListingDao
import com.example.mapboxtestapp.data.local.dao.OutboxDao
import com.example.mapboxtestapp.data.local.entity.ListingEntity
import com.example.mapboxtestapp.data.local.entity.OutboxEntity
import com.example.mapboxtestapp.data.mapper.toEntity
import com.example.mapboxtestapp.data.remote.FoodApi
import com.example.mapboxtestapp.data.remote.dto.CreateListingPayload
import com.example.mapboxtestapp.data.remote.dto.ErrorEnvelope
import com.example.mapboxtestapp.data.remote.dto.StatusUpdateRequest
import com.example.mapboxtestapp.data.remote.dto.UpdateListingPayload
import com.google.gson.Gson
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException

/**
 * Drains [OutboxEntity] rows into the backend, one listing at a time and oldest-first.
 *
 * - `CREATE`: multipart `POST /api/foods` (JSON in `data`, photos in `photos`). A `409`
 *   means a previous attempt already created it, so it counts as success.
 * - `UPDATE`: `PATCH /api/foods/:id` with the stored JSON (the API replaces the whole
 *   `food_details`/`location` objects).
 * - `STATUS`: `PATCH /api/foods/:id/status`; an illegal transition (`400`) is terminal.
 * - `DELETE`: `DELETE /api/foods/:id`; `404` means it is already gone.
 *
 * `4xx` marks the row + listing as `FAILED` (user action needed); `IOException`/`5xx` are
 * rethrown so WorkManager retries with backoff. A [Mutex] keeps the immediate flush and
 * the worker from processing the same rows twice.
 */
class OutboxProcessor(
    private val api: FoodApi,
    private val listingDao: ListingDao,
    private val outboxDao: OutboxDao,
    private val photoStore: PhotoStore,
    private val gson: Gson,
) {

    private val mutex = Mutex()

    /** @return true when nothing is left to attempt (no pending rows without an error). */
    suspend fun flush(): Boolean = mutex.withLock {
        val entries = outboxDao.pending()

        for (entry in entries) {
            // Failed rows wait for an explicit retry so the worker does not loop forever.
            if (entry.lastError != null) continue

            try {
                process(entry)
            } catch (e: HttpException) {
                if (e.code() in 400..499) {
                    markFailed(entry, e.readableMessage())
                } else {
                    bumpAttempt(entry)
                    throw e
                }
            } catch (e: IOException) {
                bumpAttempt(entry)
                throw e
            }
        }

        outboxDao.pending().none { it.lastError == null }
    }

    private suspend fun process(entry: OutboxEntity) {
        when (entry.operation) {
            OutboxEntity.CREATE -> processCreate(entry)
            OutboxEntity.UPDATE -> processUpdate(entry)
            OutboxEntity.STATUS -> processStatus(entry)
            OutboxEntity.DELETE -> processDelete(entry)
            else -> outboxDao.delete(entry)
        }
    }

    private suspend fun processCreate(entry: OutboxEntity) {
        // Validate the stored payload so a corrupted row fails clearly instead of silently.
        gson.fromJson(entry.payloadJson, CreateListingPayload::class.java)
        val localPhotos = listingDao.findById(entry.foodId)?.localPhotoUris.orEmpty()

        val parts = localPhotos.mapNotNull { path ->
            File(path).takeIf { it.exists() }?.let { file ->
                MultipartBody.Part.createFormData(
                    "photos",
                    file.name,
                    file.asRequestBody(JPEG_MEDIA_TYPE),
                )
            }
        }

        val response = try {
            api.createFood(
                data = entry.payloadJson.toRequestBody(JSON_MEDIA_TYPE),
                photos = parts,
            )
        } catch (e: HttpException) {
            if (e.code() == 409) {
                // Already created by an earlier attempt whose response was lost.
                markSynced(entry, clearPhotos = true)
                return
            }
            throw e
        }

        val listing = requireNotNull(response.data) {
            "Respons server tidak berisi listing"
        }.toEntity() ?: throw IOException("Respons listing tidak valid")

        listingDao.upsert(
            listing.copy(
                syncState = ListingEntity.SYNCED,
                localPhotoUris = emptyList(),
                lastSyncError = null,
            )
        )
        photoStore.delete(localPhotos)
        outboxDao.delete(entry)
    }

    private suspend fun processUpdate(entry: OutboxEntity) {
        val payload = gson.fromJson(entry.payloadJson, UpdateListingPayload::class.java)
        val response = api.updateFood(entry.foodId, payload)
        val existing = listingDao.findById(entry.foodId)

        val listing = requireNotNull(response.data) {
            "Respons server tidak berisi listing"
        }.toEntity() ?: throw IOException("Respons listing tidak valid")

        listingDao.upsert(
            listing.copy(
                contributorName = existing?.contributorName,
                contributorPhone = existing?.contributorPhone,
                contributorAvatar = existing?.contributorAvatar,
                localPhotoUris = existing?.localPhotoUris.orEmpty(),
                syncState = ListingEntity.SYNCED,
                lastSyncError = null,
            )
        )
        outboxDao.delete(entry)
    }

    private suspend fun processStatus(entry: OutboxEntity) {
        val response = api.updateFoodStatus(
            entry.foodId,
            StatusUpdateRequest(status = entry.payloadJson),
        )
        val existing = listingDao.findById(entry.foodId)

        val listing = requireNotNull(response.data) {
            "Respons server tidak berisi listing"
        }.toEntity() ?: throw IOException("Respons listing tidak valid")

        listingDao.upsert(
            listing.copy(
                contributorName = existing?.contributorName,
                contributorPhone = existing?.contributorPhone,
                contributorAvatar = existing?.contributorAvatar,
                localPhotoUris = existing?.localPhotoUris.orEmpty(),
                syncState = ListingEntity.SYNCED,
                lastSyncError = null,
            )
        )
        outboxDao.delete(entry)
    }

    private suspend fun processDelete(entry: OutboxEntity) {
        val response = api.deleteFood(entry.foodId)

        if (response.isSuccessful || response.code() == 404) {
            listingDao.findById(entry.foodId)?.localPhotoUris?.let(photoStore::delete)
            listingDao.deleteById(entry.foodId)
            outboxDao.delete(entry)
            return
        }

        throw HttpException(response)
    }

    private suspend fun markSynced(entry: OutboxEntity, clearPhotos: Boolean) {
        val existing = listingDao.findById(entry.foodId)

        if (existing != null) {
            val localPhotos = existing.localPhotoUris
            listingDao.upsert(
                existing.copy(
                    syncState = ListingEntity.SYNCED,
                    localPhotoUris = if (clearPhotos) emptyList() else localPhotos,
                    lastSyncError = null,
                )
            )
            if (clearPhotos) photoStore.delete(localPhotos)
        }

        outboxDao.delete(entry)
    }

    private suspend fun markFailed(entry: OutboxEntity, message: String) {
        outboxDao.update(
            entry.copy(
                attempts = entry.attempts + 1,
                lastError = message,
            )
        )

        listingDao.findById(entry.foodId)?.let { listing ->
            listingDao.upsert(
                listing.copy(
                    syncState = ListingEntity.FAILED,
                    lastSyncError = message,
                )
            )
        }
    }

    private suspend fun bumpAttempt(entry: OutboxEntity) {
        outboxDao.update(entry.copy(attempts = entry.attempts + 1))
    }

    private fun HttpException.readableMessage(): String {
        val serverMessage = runCatching {
            response()?.errorBody()?.string()
                ?.let { body -> gson.fromJson(body, ErrorEnvelope::class.java) }
                ?.error?.message
        }.getOrNull()

        return serverMessage ?: "Permintaan gagal (kode ${code()})"
    }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json".toMediaType()
        val JPEG_MEDIA_TYPE = "image/jpeg".toMediaType()
    }
}
