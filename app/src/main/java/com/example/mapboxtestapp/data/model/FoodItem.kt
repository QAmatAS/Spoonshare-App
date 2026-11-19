package com.example.mapboxtestapp.data.model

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
    val whatsappNumber: String = "6281234567890",
    val latitude: Double? = null,
    val longitude: Double? = null,
)
