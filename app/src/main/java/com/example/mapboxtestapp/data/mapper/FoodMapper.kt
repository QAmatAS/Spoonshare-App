package com.example.mapboxtestapp.data.mapper

import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.FoodTag
import com.example.mapboxtestapp.data.remote.dto.FoodListingDto
import com.example.mapboxtestapp.data.remote.resolveApiUrl
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private const val ISO_UTC_PATTERN = "yyyy-MM-dd'T'HH:mm:ss'Z'"
private const val VERIFICATION_APPROVED = "approved"

/**
 * Converts the backend JSON shape into the [FoodItem] consumed by the UI.
 *
 * Returns `null` when the payload is missing the fields the detail screen needs
 * (id, food details and title) instead of throwing, so a single malformed
 * listing cannot take down the whole list.
 *
 * Listings with [FoodItem.latitude]/[FoodItem.longitude] are rendered as map pins.
 * Relative `photo_urls` entries are expanded against `BuildConfig.API_BASE_URL` so the
 * image is downloaded from the same backend that served the listing.
 */
fun FoodListingDto.toFoodItem(): FoodItem? {
    val id = foodId ?: return null
    val details = foodDetails ?: return null
    val title = details.title ?: return null
    val place = location

    val latitude = place?.coordinates?.latitude
    val longitude = place?.coordinates?.longitude

    return FoodItem(
        id = id,
        title = title,
        portionText = details.quantityPortions?.let { "$it porsi" } ?: "Porsi tidak diketahui",
        category = details.category.orEmpty(),
        location = place?.locationName.orEmpty(),
        tags = details.dietaryTags.orEmpty().map { FoodTag(it, isPrimary = true) } +
            FoodTag(statusLabel(status), isPrimary = false),
        imageUrl = resolveApiUrl(details.photoUrls?.firstOrNull()),
        description = details.description.orEmpty(),
        address = place?.addressText.orEmpty(),
        coordinates = if (latitude != null && longitude != null) {
            String.format(Locale.US, "%.4f, %.4f", latitude, longitude)
        } else {
            ""
        },
        pickupInstructions = place?.pickupNotes.orEmpty(),
        statusTags = buildList {
            add(FoodTag(statusLabel(status), isPrimary = true))
            if (verificationStatus == VERIFICATION_APPROVED) {
                add(FoodTag("Terverifikasi", isPrimary = true))
            }
        },
        expiryText = details.expiryTimestamp?.let(::formatExpiryText)
            ?: "Batas konsumsi tidak diketahui",
        googleMapsUrl = place?.externalMapUrl.orEmpty(),
        latitude = latitude,
        longitude = longitude,
    )
}

/** Turns `available` into the Indonesian label shown on the card. */
private fun statusLabel(status: String?): String = when (status?.lowercase(Locale.US)) {
    "available" -> "Tersedia"
    "reserved", "claimed" -> "Diklaim"
    "completed", "picked_up" -> "Selesai"
    "expired" -> "Kedaluwarsa"
    else -> "Tersedia"
}

/**
 * Formats the ISO-8601 UTC timestamp as local Malang time, e.g.
 * `Batas konsumsi: 17 Nov 2026, 21.00 WIB`.
 */
private fun formatExpiryText(isoTimestamp: String): String {
    val parsed = runCatching {
        SimpleDateFormat(ISO_UTC_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(isoTimestamp)
    }.getOrNull() ?: return "Batas konsumsi: $isoTimestamp"

    val formatted = SimpleDateFormat("d MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID")).apply {
        timeZone = TimeZone.getTimeZone("Asia/Jakarta")
    }.format(parsed)

    return "Batas konsumsi: $formatted WIB"
}
