package com.example.mapboxtestapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class VolunteerDto(
    @SerializedName("volunteer_id") val volunteerId: String? = null,
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("whatsapp") val whatsapp: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("has_ktp") val hasKtp: Boolean? = null,
    @SerializedName("ktp_url") val ktpUrl: String? = null,
    @SerializedName("review") val review: VolunteerReviewDto? = null,
    @SerializedName("submitted_at") val submittedAt: String? = null,
)

data class VolunteerReviewDto(
    @SerializedName("reviewed_by") val reviewedBy: String? = null,
    @SerializedName("reviewed_at") val reviewedAt: String? = null,
    @SerializedName("rejection_reason") val rejectionReason: String? = null,
)

data class VolunteerSummaryDto(
    @SerializedName("total") val total: Int? = null,
    @SerializedName("pending") val pending: Int? = null,
    @SerializedName("approved") val approved: Int? = null,
    @SerializedName("rejected") val rejected: Int? = null,
)

data class VolunteerListResponse(
    @SerializedName("summary") val summary: VolunteerSummaryDto? = null,
    @SerializedName("count") val count: Int? = null,
    @SerializedName("total") val total: Int? = null,
    @SerializedName("page") val page: Int? = null,
    @SerializedName("limit") val limit: Int? = null,
    @SerializedName("hasMore") val hasMore: Boolean? = null,
    @SerializedName("data") val data: List<VolunteerDto>? = null,
)

data class VolunteerApplyRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("whatsapp") val whatsapp: String,
    @SerializedName("email") val email: String,
)

data class VolunteerReviewRequest(
    @SerializedName("decision") val decision: String,
    @SerializedName("reason") val reason: String? = null,
)
