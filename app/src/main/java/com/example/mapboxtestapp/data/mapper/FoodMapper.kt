package com.example.mapboxtestapp.data.mapper

import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.remote.dto.FoodListingDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Converts the backend JSON shape into the [FoodItem] consumed by the UI.
 *
 * The real pipeline goes DTO -> [ListingEntity][com.example.mapboxtestapp.data.local.entity.ListingEntity]
 * -> [FoodItem] (`EntityMappers.kt`); this entry point is kept for previews and for the
 * mapper tests, and returns `null` for payloads missing the fields the UI needs.
 */
fun FoodListingDto.toFoodItem(): FoodItem? = toEntity()?.toFoodItem()

/** Turns `available` into the Indonesian label shown on the card. */
internal fun statusLabel(status: String?): String = when (status?.lowercase(Locale.US)) {
    "available" -> "Tersedia"
    "reserved", "claimed" -> "Dipesan"
    "completed", "picked_up" -> "Sudah diambil"
    "expired" -> "Kedaluwarsa"
    "cancelled" -> "Dibatalkan"
    else -> "Tersedia"
}

/** Verification badge shown next to the availability tag. */
internal fun verificationLabel(verificationStatus: String?): String? =
    when (verificationStatus?.lowercase(Locale.US)) {
        "approved" -> "Terverifikasi"
        "pending" -> "Menunggu verifikasi"
        "rejected" -> "Ditolak"
        else -> null
    }

/**
 * Formats the ISO-8601 UTC timestamp as local Malang time, e.g.
 * `Batas konsumsi: 17 Nov 2026, 21.00 WIB`.
 */
internal fun formatExpiryText(isoTimestamp: String): String {
    val parsed = parseIsoUtc(isoTimestamp) ?: return "Batas konsumsi: $isoTimestamp"

    val formatted = SimpleDateFormat("d MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID")).apply {
        timeZone = TimeZone.getTimeZone("Asia/Jakarta")
    }.format(parsed)

    return "Batas konsumsi: $formatted WIB"
}

/**
 * Parses both `2026-11-23T16:21:58Z` and the millisecond variant
 * `2026-11-23T16:21:58.277Z` used by the current backend.
 */
internal fun parseIsoUtc(timestamp: String): Date? {
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
    )

    for (pattern in patterns) {
        val parsed = runCatching {
            SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(timestamp)
        }.getOrNull()

        if (parsed != null) return parsed
    }

    return null
}
