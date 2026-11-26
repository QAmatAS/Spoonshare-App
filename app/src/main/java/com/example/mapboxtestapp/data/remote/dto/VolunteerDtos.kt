package com.example.mapboxtestapp.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * One volunteer application as returned by the `/api/volunteers` endpoints.
 *
 * Every field is nullable/defaulted because Gson bypasses Kotlin constructors, so a
 * missing JSON key arrives as `null` instead of failing.
 */
data class VolunteerDto(
    @SerializedName("volunteer_id") val volunteerId: String? = null,
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("whatsapp") val whatsapp: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("has_ktp") val hasKtp: Boolean? = null,
    /** Relative path such as `/api/volunteers/vol_1a2b3c4d/ktp` (needs the Bearer token). */
    @SerializedName("ktp_url") val ktpUrl: String? = null,
    @SerializedName("review") val review: VolunteerReviewDto? = null,
    @SerializedName("submitted_at") val submittedAt: String? = null,
)

data class VolunteerReviewDto(
    @SerializedName("reviewed_by") val reviewedBy: String? = null,
    @SerializedName("reviewed_at") val reviewedAt: String? = null,
    @SerializedName("rejection_reason") val rejectionReason: String? = null,
)

/** Header counts of `GET /api/volunteers` (independent of the status filter). */
data class VolunteerSummaryDto(
    @SerializedName("total") val total: Int? = null,
    @SerializedName("pending") val pending: Int? = null,
    @SerializedName("approved") val approved: Int? = null,
    @SerializedName("rejected") val rejected: Int? = null,
)

/** Response of `GET /api/volunteers` (admin only). */
data class VolunteerListResponse(
    @SerializedName("summary") val summary: VolunteerSummaryDto? = null,
    @SerializedName("count") val count: Int? = null,
    @SerializedName("total") val total: Int? = null,
    @SerializedName("page") val page: Int? = null,
    @SerializedName("limit") val limit: Int? = null,
    @SerializedName("hasMore") val hasMore: Boolean? = null,
    @SerializedName("data") val data: List<VolunteerDto>? = null,
)

/** JSON sent in the `data` part of `POST /api/volunteers` (next to the `ktp` file). */
data class VolunteerApplyRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("whatsapp") val whatsapp: String,
    @SerializedName("email") val email: String,
)

/** Body of `PATCH /api/volunteers/{id}/review`. [reason] is required when rejecting. */
data class VolunteerReviewRequest(
    @SerializedName("decision") val decision: String,
    @SerializedName("reason") val reason: String? = null,
)
