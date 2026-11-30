package com.example.mapboxtestapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MyListingsResponse(
    val summary: MyListingsSummaryDto? = null,
    val count: Int? = null,
    val total: Int? = null,
    val page: Int? = null,
    val limit: Int? = null,
    val hasMore: Boolean? = null,
    val data: List<FoodListingDto>? = null,
)

data class MyListingsSummaryDto(
    val total: Int? = null,
    val pending: Int? = null,
    val approved: Int? = null,
    val rejected: Int? = null,
)
