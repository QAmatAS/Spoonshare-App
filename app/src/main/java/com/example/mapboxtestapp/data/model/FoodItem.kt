package com.example.mapboxtestapp.data.model

import java.util.Locale

data class FoodTag(
    val text: String,
    val isPrimary: Boolean = true,
)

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
    val syncState: String = SYNCED,
    val syncError: String? = null,
) {
    val hasPendingSync: Boolean get() = syncState != SYNCED

    val isSyncFailed: Boolean get() = syncState == FAILED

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
