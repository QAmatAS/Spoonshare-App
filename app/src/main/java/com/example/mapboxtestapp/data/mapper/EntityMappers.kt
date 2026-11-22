package com.example.mapboxtestapp.data.mapper

import com.example.mapboxtestapp.data.local.entity.ListingEntity
import com.example.mapboxtestapp.data.local.entity.UserEntity
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.FoodTag
import com.example.mapboxtestapp.data.model.User
import com.example.mapboxtestapp.data.remote.dto.FoodListingDto
import com.example.mapboxtestapp.data.remote.resolveApiUrl
import java.util.Locale

private const val DEFAULT_UNIT = "porsi"

/**
 * Backend listing -> DB row. Returns `null` when the payload is missing the fields the
 * UI needs (id, food details, title), so one malformed listing cannot fail a whole page.
 */
fun FoodListingDto.toEntity(cachedAt: Long = System.currentTimeMillis()): ListingEntity? {
    val id = foodId ?: return null
    val details = foodDetails ?: return null
    val title = details.title ?: return null
    val place = location

    return ListingEntity(
        foodId = id,
        contributorId = contributorId.orEmpty(),
        title = title,
        description = details.description.orEmpty(),
        category = details.category.orEmpty(),
        dietaryTags = details.dietaryTags.orEmpty(),
        quantityPortions = details.quantityPortions ?: 1,
        quantityUnit = details.quantityUnit?.takeIf { it.isNotBlank() } ?: DEFAULT_UNIT,
        expiryTimestamp = details.expiryTimestamp,
        photoUrls = details.photoUrls.orEmpty(),
        locationName = place?.locationName.orEmpty(),
        addressText = place?.addressText.orEmpty(),
        latitude = place?.coordinates?.latitude,
        longitude = place?.coordinates?.longitude,
        pickupNotes = place?.pickupNotes.orEmpty(),
        externalMapUrl = place?.externalMapUrl.orEmpty(),
        status = status.orEmpty(),
        verificationStatus = verificationStatus.orEmpty(),
        rejectionReason = verificationDetails?.rejectionReason,
        createdAt = createdAt,
        updatedAt = updatedAt,
        contributorName = contributor?.displayName,
        contributorPhone = contributor?.phone,
        contributorAvatar = contributor?.avatarUrl,
        cachedAt = cachedAt,
    )
}

/** DB row -> UI model. Photo URLs are resolved against the API base URL here. */
fun ListingEntity.toFoodItem(): FoodItem {
    val unit = quantityUnit.takeIf { it.isNotBlank() } ?: DEFAULT_UNIT
    val verifiedBadge = verificationLabel(verificationStatus)

    return FoodItem(
        id = foodId,
        title = title,
        portionText = "$quantityPortions $unit",
        category = category,
        location = locationName,
        tags = dietaryTags.map { FoodTag(it, isPrimary = true) } +
            FoodTag(statusLabel(status), isPrimary = false),
        imageUrl = localPhotoUris.firstOrNull()?.let { "file://$it" }
            ?: resolveApiUrl(photoUrls.firstOrNull()),
        description = description,
        address = addressText,
        coordinates = if (latitude != null && longitude != null) {
            String.format(Locale.US, "%.4f, %.4f", latitude, longitude)
        } else {
            ""
        },
        pickupInstructions = pickupNotes,
        statusTags = buildList {
            add(FoodTag(statusLabel(status), isPrimary = true))
            if (verifiedBadge != null) add(FoodTag(verifiedBadge, isPrimary = true))
        },
        expiryText = expiryTimestamp?.let(::formatExpiryText)
            ?: "Batas konsumsi tidak diketahui",
        googleMapsUrl = externalMapUrl,
        whatsappNumber = contributorPhone.orEmpty(),
        latitude = latitude,
        longitude = longitude,
        quantityUnit = unit,
        quantityPortions = quantityPortions,
        expiryTimestamp = expiryTimestamp,
        status = status,
        verificationStatus = verificationStatus,
        rejectionReason = rejectionReason,
        contributorName = contributorName,
        contributorAvatar = contributorAvatar,
        updatedAt = updatedAt,
        syncState = syncState,
        syncError = lastSyncError,
    )
}

/** Cached `/api/me` user -> DB row. */
fun User.toEntity(cachedAt: Long = System.currentTimeMillis()): UserEntity = UserEntity(
    userId = userId.ifBlank { id },
    id = id,
    name = name,
    email = email,
    role = role,
    displayName = displayName,
    avatarUrl = avatarUrl,
    bio = bio,
    phone = phone,
    totalSubmitted = totalSubmitted,
    totalApproved = totalApproved,
    rating = rating,
    createdAt = createdAt,
    updatedAt = updatedAt,
    cachedAt = cachedAt,
)

/** DB row -> UI model. */
fun UserEntity.toUser(): User = User(
    id = id,
    name = name,
    email = email,
    userId = userId,
    role = role,
    displayName = displayName,
    avatarUrl = avatarUrl,
    bio = bio,
    phone = phone,
    totalSubmitted = totalSubmitted,
    totalApproved = totalApproved,
    rating = rating,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
