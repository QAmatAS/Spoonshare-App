package com.example.mapboxtestapp.data.repository

import androidx.room.withTransaction
import com.example.mapboxtestapp.data.local.AppDatabase
import com.example.mapboxtestapp.data.local.PhotoStore
import com.example.mapboxtestapp.data.local.dao.ListingDao
import com.example.mapboxtestapp.data.local.dao.OutboxDao
import com.example.mapboxtestapp.data.local.dao.SyncStateDao
import com.example.mapboxtestapp.data.local.entity.ListingEntity
import com.example.mapboxtestapp.data.local.entity.OutboxEntity
import com.example.mapboxtestapp.data.local.entity.SyncStateEntity
import com.example.mapboxtestapp.data.mapper.toFoodItem
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.remote.dto.CoordinatesPayload
import com.example.mapboxtestapp.data.remote.dto.CreateListingPayload
import com.example.mapboxtestapp.data.remote.dto.FoodDetailsPayload
import com.example.mapboxtestapp.data.remote.dto.FoodLocationPayload
import com.example.mapboxtestapp.data.remote.dto.UpdateListingPayload
import com.example.mapboxtestapp.data.sync.FeedSyncer
import com.example.mapboxtestapp.data.sync.OutboxScheduler
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * [FoodRepository] backed by Room for reads and the REST API for sync.
 *
 * Writes are optimistic: the local row changes immediately, an [OutboxEntity] row keeps
 * the request that still has to be sent, and [OutboxScheduler] drains the queue when the
 * network allows it. The UI therefore never waits for the server to accept a write.
 */
class FoodRepositoryImpl(
    private val database: AppDatabase,
    private val listingDao: ListingDao,
    private val outboxDao: OutboxDao,
    private val syncStateDao: SyncStateDao,
    private val feedSyncer: FeedSyncer,
    private val photoStore: PhotoStore,
    private val outboxScheduler: OutboxScheduler,
    private val gson: Gson,
) : FoodRepository {

    override fun observeListings(): Flow<List<FoodItem>> =
        listingDao.observeAll().map { rows -> rows.map { it.toFoodItem() } }

    override fun observeOwnedListings(contributorId: String): Flow<List<FoodItem>> =
        listingDao.observeOwned(contributorId).map { rows -> rows.map { it.toFoodItem() } }

    override suspend fun syncFeed(query: String?): FoodSyncResult =
        try {
            FoodSyncResult.Success(feedSyncer.pullFeed(query))
        } catch (e: HttpException) {
            FoodSyncResult.Error(e.toReadableMessage())
        } catch (e: IOException) {
            FoodSyncResult.Error(OFFLINE_MESSAGE)
        } catch (e: Exception) {
            FoodSyncResult.Error(e.message ?: "Terjadi kesalahan tak terduga")
        }

    override suspend fun refreshListing(foodId: String): FoodSyncResult =
        try {
            val listing = feedSyncer.fetchListing(foodId)
            if (listing == null) {
                FoodSyncResult.Error("Listing tidak ditemukan")
            } else {
                FoodSyncResult.Success(1)
            }
        } catch (e: HttpException) {
            FoodSyncResult.Error(e.toReadableMessage())
        } catch (e: IOException) {
            FoodSyncResult.Error(OFFLINE_MESSAGE)
        } catch (e: Exception) {
            FoodSyncResult.Error(e.message ?: "Terjadi kesalahan tak terduga")
        }

    override suspend fun lastSyncedAt(): Long? =
        syncStateDao.get(SyncStateEntity.SCOPE_FEED)?.lastSyncedAt

    override suspend fun syncMyListings(contributorId: String): MyListingsResult =
        try {
            val snapshot = feedSyncer.pullMyListings(contributorId)
            MyListingsResult.Success(
                summary = snapshot.summary,
                listings = snapshot.listings,
            )
        } catch (e: HttpException) {
            MyListingsResult.Error(e.toReadableMessage())
        } catch (e: IOException) {
            MyListingsResult.Error(OFFLINE_MESSAGE)
        } catch (e: Exception) {
            MyListingsResult.Error(e.message ?: "Terjadi kesalahan tak terduga")
        }

    override suspend fun fetchPendingListings(): PendingListingsResult =
        try {
            PendingListingsResult.Success(feedSyncer.fetchPendingListings())
        } catch (e: HttpException) {
            PendingListingsResult.Error(e.toReadableMessage())
        } catch (e: IOException) {
            PendingListingsResult.Error(OFFLINE_MESSAGE)
        } catch (e: Exception) {
            PendingListingsResult.Error(e.message ?: "Terjadi kesalahan tak terduga")
        }

    override suspend fun verifyListing(
        foodId: String,
        approved: Boolean,
        rejectionReason: String?,
    ): FoodSyncResult =
        try {
            feedSyncer.verifyListing(foodId, approved, rejectionReason)
            FoodSyncResult.Success(1)
        } catch (e: HttpException) {
            val message = if (e.code() == 400) {
                "Verifikasi gagal: keputusan atau alasan penolakan tidak valid."
            } else {
                e.toReadableMessage()
            }
            FoodSyncResult.Error(message)
        } catch (e: IOException) {
            FoodSyncResult.Error(OFFLINE_MESSAGE)
        } catch (e: Exception) {
            FoodSyncResult.Error(e.message ?: "Gagal memverifikasi listing")
        }

    override suspend fun createListing(
        draft: NewListingDraft,
        contributorId: String,
    ): FoodSyncResult =
        try {
            val foodId = generateFoodId()
            // Copy + downscale first: if the photos cannot be read, nothing is queued.
            val localPhotos = photoStore.importPhotos(draft.photoUris, foodId)
            val expiry = isoFromNow(draft.expiryHours)
            val now = isoFromNow(0)

            val payload = CreateListingPayload(
                foodId = foodId,
                foodDetails = FoodDetailsPayload(
                    title = draft.title,
                    description = draft.description,
                    category = draft.category,
                    quantityPortions = draft.portions,
                    quantityUnit = draft.unit,
                    expiryTimestamp = expiry,
                ),
                location = FoodLocationPayload(
                    locationName = draft.locationName,
                    addressText = draft.address,
                    coordinates = CoordinatesPayload(draft.latitude, draft.longitude),
                    pickupNotes = draft.pickupNotes,
                ),
            )

            val entity = ListingEntity(
                foodId = foodId,
                contributorId = contributorId,
                title = draft.title,
                description = draft.description,
                category = draft.category,
                dietaryTags = emptyList(),
                quantityPortions = draft.portions,
                quantityUnit = draft.unit,
                expiryTimestamp = expiry,
                photoUrls = emptyList(),
                locationName = draft.locationName,
                addressText = draft.address,
                latitude = draft.latitude,
                longitude = draft.longitude,
                pickupNotes = draft.pickupNotes,
                externalMapUrl = "https://maps.google.com/?q=${draft.latitude},${draft.longitude}",
                status = "available",
                verificationStatus = "pending",
                rejectionReason = null,
                createdAt = now,
                updatedAt = now,
                contributorName = null,
                contributorPhone = null,
                contributorAvatar = null,
                localPhotoUris = localPhotos,
                syncState = ListingEntity.PENDING_CREATE,
            )

            database.withTransaction {
                listingDao.upsert(entity)
                outboxDao.insert(
                    OutboxEntity(
                        foodId = foodId,
                        operation = OutboxEntity.CREATE,
                        payloadJson = gson.toJson(payload),
                    )
                )
            }

            outboxScheduler.flushNow()
            FoodSyncResult.Success(1)
        } catch (e: Exception) {
            FoodSyncResult.Error(e.message ?: "Gagal menyimpan listing")
        }

    override suspend fun updateStatus(foodId: String, status: String): FoodSyncResult =
        try {
            val existing = listingDao.findById(foodId)
                ?: return FoodSyncResult.Error("Listing tidak ditemukan")

            database.withTransaction {
                listingDao.upsert(
                    existing.copy(
                        status = status,
                        syncState = ListingEntity.PENDING_STATUS,
                        lastSyncError = null,
                    )
                )
                outboxDao.insert(
                    OutboxEntity(
                        foodId = foodId,
                        operation = OutboxEntity.STATUS,
                        payloadJson = status,
                    )
                )
            }

            outboxScheduler.flushNow()
            FoodSyncResult.Success(1)
        } catch (e: Exception) {
            FoodSyncResult.Error(e.message ?: "Gagal mengubah status")
        }

    override suspend fun deleteListing(foodId: String): FoodSyncResult =        try {
            val existing = listingDao.findById(foodId)
                ?: return FoodSyncResult.Error("Listing tidak ditemukan")

            database.withTransaction {
                listingDao.upsert(existing.copy(syncState = ListingEntity.PENDING_DELETE))
                outboxDao.insert(
                    OutboxEntity(
                        foodId = foodId,
                        operation = OutboxEntity.DELETE,
                        payloadJson = "{}",
                    )
                )
            }

            outboxScheduler.flushNow()
            FoodSyncResult.Success(1)
        } catch (e: Exception) {
            FoodSyncResult.Error(e.message ?: "Gagal menghapus listing")
        }

    override suspend fun updateListing(
        foodId: String,
        draft: NewListingDraft,
    ): FoodSyncResult =
        try {
            val existing = listingDao.findById(foodId)
                ?: return FoodSyncResult.Error("Listing tidak ditemukan")
            val expiry = isoFromNow(draft.expiryHours)

            val payload = UpdateListingPayload(
                foodDetails = FoodDetailsPayload(
                    title = draft.title,
                    description = draft.description,
                    category = draft.category,
                    dietaryTags = existing.dietaryTags,
                    quantityPortions = draft.portions,
                    quantityUnit = draft.unit,
                    expiryTimestamp = expiry,
                    photoUrls = existing.photoUrls,
                ),
                location = FoodLocationPayload(
                    locationName = draft.locationName,
                    addressText = draft.address,
                    coordinates = CoordinatesPayload(
                        latitude = draft.latitude,
                        longitude = draft.longitude,
                    ),
                    pickupNotes = draft.pickupNotes,
                    externalMapUrl = "https://maps.google.com/?q=${draft.latitude},${draft.longitude}",
                ),
            )

            database.withTransaction {
                listingDao.upsert(
                    existing.copy(
                        title = draft.title,
                        description = draft.description,
                        category = draft.category,
                        quantityPortions = draft.portions,
                        quantityUnit = draft.unit,
                        expiryTimestamp = expiry,
                        locationName = draft.locationName,
                        addressText = draft.address,
                        latitude = draft.latitude,
                        longitude = draft.longitude,
                        pickupNotes = draft.pickupNotes,
                        externalMapUrl = "https://maps.google.com/?q=${draft.latitude},${draft.longitude}",
                        syncState = ListingEntity.PENDING_UPDATE,
                        lastSyncError = null,
                    )
                )
                outboxDao.insert(
                    OutboxEntity(
                        foodId = foodId,
                        operation = OutboxEntity.UPDATE,
                        payloadJson = gson.toJson(payload),
                    )
                )
            }

            outboxScheduler.flushNow()
            FoodSyncResult.Success(1)
        } catch (e: Exception) {
            FoodSyncResult.Error(e.message ?: "Gagal menyimpan perubahan")
        }

    override suspend fun retryListing(foodId: String): FoodSyncResult =        try {
            val entries = outboxDao.pendingFor(foodId)
            entries.forEach { entry -> outboxDao.update(entry.copy(lastError = null)) }

            listingDao.findById(foodId)?.let { listing ->
                listingDao.upsert(
                    listing.copy(
                        syncState = entries.firstOrNull()?.let { pendingStateFor(it.operation) }
                            ?: ListingEntity.SYNCED,
                        lastSyncError = null,
                    )
                )
            }

            outboxScheduler.flushNow()
            FoodSyncResult.Success(entries.size)
        } catch (e: Exception) {
            FoodSyncResult.Error(e.message ?: "Gagal menyinkronkan ulang")
        }

    private fun pendingStateFor(operation: String): String = when (operation) {
        OutboxEntity.CREATE -> ListingEntity.PENDING_CREATE
        OutboxEntity.UPDATE -> ListingEntity.PENDING_UPDATE
        OutboxEntity.STATUS -> ListingEntity.PENDING_STATUS
        OutboxEntity.DELETE -> ListingEntity.PENDING_DELETE
        else -> ListingEntity.SYNCED
    }

    private fun HttpException.toReadableMessage(): String = when (code()) {
        401 -> "Sesi berakhir. Silakan login ulang."
        403 -> "Akses ditolak. Hanya admin yang dapat melakukan aksi ini."
        in 500..599 -> "Server sedang bermasalah. Coba lagi nanti."
        else -> "Gagal memuat data makanan (kode ${code()})"
    }

    private fun generateFoodId(): String =
        "food_" + UUID.randomUUID().toString().replace("-", "").take(8)

    private fun isoFromNow(hours: Int): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date(System.currentTimeMillis() + hours * 3_600_000L))

    private companion object {
        const val OFFLINE_MESSAGE =
            "Tidak dapat terhubung ke server. Periksa koneksi internet."
    }
}
