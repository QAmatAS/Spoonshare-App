package com.example.mapboxtestapp.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * `GET /api/me/listings` response: the signed-in user's own listings (including rejected
 * and cancelled ones) plus a stable per-verification summary.
 *
 * The summary is independent of the active filter, so header badges do not change when a
 * filter is applied.
 */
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
