package com.example.mapboxtestapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Offline copy of a food listing.
 *
 * Raw API values are stored (relative `photoUrls`, ISO timestamps) so display formatting
 * and base-URL resolution stay in the mapper and can change without a migration.
 *
 * @property localPhotoUris Photos picked for an offline create, as absolute file paths.
 *   They are shown immediately and replaced by server URLs after the upload succeeds.
 * @property syncState `SYNCED`, or one of the `PENDING_*`/`FAILED` states while the
 *   outbox still owes the server a write.
 */
@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey val foodId: String,
    val contributorId: String,
    val title: String,
    val description: String,
    val category: String,
    val dietaryTags: List<String>,
    val quantityPortions: Int,
    val quantityUnit: String,
    val expiryTimestamp: String?,
    val photoUrls: List<String>,
    val locationName: String,
    val addressText: String,
    val latitude: Double?,
    val longitude: Double?,
    val pickupNotes: String,
    val externalMapUrl: String,
    val status: String,
    val verificationStatus: String,
    val rejectionReason: String?,
    val createdAt: String?,
    val updatedAt: String?,
    val contributorName: String?,
    val contributorPhone: String?,
    val contributorAvatar: String?,
    @ColumnInfo(defaultValue = "") val localPhotoUris: List<String> = emptyList(),
    val lastSyncError: String? = null,
    val syncState: String = SYNCED,
    val cachedAt: Long = System.currentTimeMillis(),
) {
    companion object {
        const val SYNCED = "SYNCED"
        const val PENDING_CREATE = "PENDING_CREATE"
        const val PENDING_UPDATE = "PENDING_UPDATE"
        const val PENDING_STATUS = "PENDING_STATUS"
        const val PENDING_DELETE = "PENDING_DELETE"
        const val FAILED = "FAILED"
    }
}
