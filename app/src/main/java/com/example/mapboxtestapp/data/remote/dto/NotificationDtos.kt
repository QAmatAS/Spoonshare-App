package com.example.mapboxtestapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class NewListingsResponse(
    @SerializedName("server_time") val serverTime: String? = null,
    val count: Int? = null,
    val items: List<NewListingItemDto>? = null,
)

data class NewListingItemDto(
    @SerializedName("food_id") val foodId: String? = null,
    @SerializedName("contributor_id") val contributorId: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("verification_status") val verificationStatus: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("food_details") val foodDetails: FoodDetailsDto? = null,
    @SerializedName("location") val location: FoodLocationDto? = null,
    val title: String? = null,
    val category: String? = null,
    @SerializedName("quantity_portions") val quantityPortions: Int? = null,
    @SerializedName("quantity_unit") val quantityUnit: String? = null,
    @SerializedName("location_name") val locationName: String? = null,
    @SerializedName("photo_url") val photoUrl: String? = null,
    @SerializedName("distance_km") val distanceKm: Double? = null,
)
