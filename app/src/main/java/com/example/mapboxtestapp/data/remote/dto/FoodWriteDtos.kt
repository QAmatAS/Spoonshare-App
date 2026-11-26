package com.example.mapboxtestapp.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Bodies for the write endpoints.
 *
 * `POST /api/foods` and `PATCH /api/foods/:id` expect the same nested shape as the read
 * response, so the outbox can store the JSON and replay it without a second model.
 * `contributor_id`, `status` and verification are decided by the server.
 */
data class CreateListingPayload(
    @SerializedName("food_id") val foodId: String,
    @SerializedName("food_details") val foodDetails: FoodDetailsPayload,
    @SerializedName("location") val location: FoodLocationPayload,
)

data class UpdateListingPayload(
    @SerializedName("food_details") val foodDetails: FoodDetailsPayload,
    @SerializedName("location") val location: FoodLocationPayload,
)

data class FoodDetailsPayload(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String = "",
    @SerializedName("category") val category: String,
    @SerializedName("dietary_tags") val dietaryTags: List<String> = emptyList(),
    @SerializedName("quantity_portions") val quantityPortions: Int,
    @SerializedName("quantity_unit") val quantityUnit: String = "porsi",
    @SerializedName("expiry_timestamp") val expiryTimestamp: String,
    @SerializedName("photo_urls") val photoUrls: List<String> = emptyList(),
)

data class FoodLocationPayload(
    @SerializedName("location_name") val locationName: String,
    @SerializedName("address_text") val addressText: String = "",
    @SerializedName("coordinates") val coordinates: CoordinatesPayload,
    @SerializedName("pickup_notes") val pickupNotes: String = "",
    @SerializedName("external_map_url") val externalMapUrl: String? = null,
)

data class CoordinatesPayload(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
)

data class StatusUpdateRequest(
    @SerializedName("status") val status: String,
)

/** Body for `PATCH /api/foods/:id/verify` (admin only): `{ decision, reason? }`. */
data class VerifyListingRequest(
    @SerializedName("decision") val decision: String,
    @SerializedName("reason") val reason: String? = null,
)
