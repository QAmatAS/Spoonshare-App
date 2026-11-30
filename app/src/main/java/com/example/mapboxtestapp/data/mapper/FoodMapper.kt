package com.example.mapboxtestapp.data.mapper

import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.remote.dto.FoodListingDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun FoodListingDto.toFoodItem(): FoodItem? = toEntity()?.toFoodItem()

internal fun statusLabel(status: String?): String = when (status?.lowercase(Locale.US)) {
    "available" -> "Tersedia"
    "reserved", "claimed" -> "Dipesan"
    "completed", "picked_up" -> "Sudah diambil"
    "expired" -> "Kedaluwarsa"
    "cancelled" -> "Dibatalkan"
    else -> "Tersedia"
}

internal fun verificationLabel(verificationStatus: String?): String? =
    when (verificationStatus?.lowercase(Locale.US)) {
        "approved" -> "Terverifikasi"
        "pending" -> "Menunggu verifikasi"
        "rejected" -> "Ditolak"
        else -> null
    }

internal fun formatExpiryText(isoTimestamp: String): String {
    val parsed = parseIsoUtc(isoTimestamp) ?: return "Batas konsumsi: $isoTimestamp"

    val formatted = SimpleDateFormat("d MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID")).apply {
        timeZone = TimeZone.getTimeZone("Asia/Jakarta")
    }.format(parsed)

    return "Batas konsumsi: $formatted WIB"
}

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
