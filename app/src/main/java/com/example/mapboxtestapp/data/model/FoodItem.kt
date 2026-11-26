package com.example.mapboxtestapp.data.model

import java.util.Locale

/**
 * Tag model associated with a food listing.
 */
data class FoodTag(
    val text: String,
    val isPrimary: Boolean = true,
)

/**
 * Data model representing an available food item listing.
 *
 * @property imageUrl Absolute URL of the listing photo, already resolved against the API
 *   base URL by the mapper; `null` when the listing has no photo.
 * @property latitude Map pin latitude; `null` when the listing has no coordinate.
 * @property longitude Map pin longitude; `null` when the listing has no coordinate.
 * @property quantityUnit Free-form unit from the API (`porsi`, `kotak`, `bungkus`, …).
 * @property whatsappNumber Contributor phone from `GET /api/foods/:id`; empty when the
 *   backend did not return a contact block (the UI hides the button).
 * @property rejectionReason Set when an admin rejected the listing.
 */
data class FoodItem(
    val id: String,
    val title: String,
    val portionText: String,
    val category: String,
    val location: String,
    val tags: List<FoodTag> = emptyList(),
    val imageUrl: String? = null,
    val description: String = "Sisa acara ulang tahun keluarga, kondisi masih hangat dan higienis.",
    val address: String = "Jl. Mawar No. 12, Lowokwaru, Malang",
    val coordinates: String = "-7.9521, 112.6142",
    val pickupInstructions: String = "Makanan ditaruh di meja pos satpam. Silakan ambil langsung tanpa perlu mengetuk rumah.",
    val statusTags: List<FoodTag> = listOf(
        FoodTag("Tersedia", isPrimary = true),
        FoodTag("Terverifikasi", isPrimary = true),
    ),
    val expiryText: String = "Batas konsumsi: 9 Nov 2026, 03.00 WIB",
    val googleMapsUrl: String = "https://maps.google.com/?q=-7.9521,112.6142",
    val whatsappNumber: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val quantityUnit: String = "porsi",
    val quantityPortions: Int = 1,
    val expiryTimestamp: String? = null,
    val status: String = "available",
    val verificationStatus: String = "",
    val rejectionReason: String? = null,
    val contributorName: String? = null,
    val contributorAvatar: String? = null,
    val updatedAt: String? = null,
    /** `SYNCED`, or a `PENDING_*`/`FAILED` marker while the outbox owes the server a write. */
    val syncState: String = SYNCED,
    /** Server/validation message for a failed queued write. */
    val syncError: String? = null,
) {
    val hasPendingSync: Boolean get() = syncState != SYNCED

    val isSyncFailed: Boolean get() = syncState == FAILED

    /**
     * Chip describing the admin verification state, or `null` when the API did not send
     * one. Listing cards show this next to the availability and dietary chips.
     */
    val verificationTag: FoodTag?
        get() = when (verificationStatus.lowercase(Locale.US)) {
            "approved" -> FoodTag("Terverifikasi", isPrimary = true)
            "pending" -> FoodTag("Menunggu verifikasi", isPrimary = false)
            "rejected" -> FoodTag("Ditolak", isPrimary = false)
            else -> null
        }

    companion object {
        const val SYNCED = "SYNCED"
        const val FAILED = "FAILED"
    }
}
