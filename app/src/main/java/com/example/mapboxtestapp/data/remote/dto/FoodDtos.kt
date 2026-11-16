package com.example.mapboxtestapp.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Envelope returned by `GET /api/foods`: `{ "count": 10, "data": [ ... ] }`.
 */
data class FoodListResponse(
    @SerializedName("count") val count: Int? = null,
    @SerializedName("data") val data: List<FoodListingDto>? = null,
)

/**
 * Response shape of a food listing returned by the backend.
 *
 * The API uses snake_case, so every field carries an explicit [SerializedName].
 * Fields are nullable/defaulted on purpose: Gson does not run Kotlin
 * constructors, so a missing JSON field would otherwise crash at runtime.
 */
data class FoodListingDto(
    @SerializedName("food_id") val foodId: String? = null,
    @SerializedName("contributor_id") val contributorId: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("verification_status") val verificationStatus: String? = null,
    @SerializedName("verification_details") val verificationDetails: VerificationDetailsDto? = null,
    @SerializedName("food_details") val foodDetails: FoodDetailsDto? = null,
    @SerializedName("location") val location: FoodLocationDto? = null,
    @SerializedName("status") val status: String? = null,
)

/** Admin review attached to a listing. */
data class VerificationDetailsDto(
    @SerializedName("verified_by_admin_id") val verifiedByAdminId: String? = null,
    @SerializedName("verified_at") val verifiedAt: String? = null,
    @SerializedName("rejection_reason") val rejectionReason: String? = null,
)

/** The consumable part of a listing. */
data class FoodDetailsDto(
    @SerializedName("title") val title: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("category") val category: String? = null,
    @SerializedName("dietary_tags") val dietaryTags: List<String>? = null,
    @SerializedName("quantity_portions") val quantityPortions: Int? = null,
    @SerializedName("expiry_timestamp") val expiryTimestamp: String? = null,
    @SerializedName("photo_urls") val photoUrls: List<String>? = null,
)

/** Where the food can be picked up. */
data class FoodLocationDto(
    @SerializedName("location_name") val locationName: String? = null,
    @SerializedName("address_text") val addressText: String? = null,
    @SerializedName("coordinates") val coordinates: CoordinatesDto? = null,
    @SerializedName("pickup_notes") val pickupNotes: String? = null,
    @SerializedName("external_map_url") val externalMapUrl: String? = null,
)

/** Geographic position of a listing, used for the map pin. */
data class CoordinatesDto(
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
)
