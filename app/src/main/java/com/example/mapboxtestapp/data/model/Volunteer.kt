package com.example.mapboxtestapp.data.model

data class Volunteer(
    val id: String,
    val userId: String,
    val fullName: String,
    val whatsapp: String,
    val email: String,
    val status: String,
    val ktpUrl: String? = null,
    val rejectionReason: String? = null,
    val submittedAt: String? = null,
) {
    val isPending: Boolean get() = status == STATUS_PENDING
    val isApproved: Boolean get() = status == STATUS_APPROVED
    val isRejected: Boolean get() = status == STATUS_REJECTED

    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_APPROVED = "approved"
        const val STATUS_REJECTED = "rejected"
    }
}

data class VolunteerSummary(
    val total: Int = 0,
    val pending: Int = 0,
    val approved: Int = 0,
    val rejected: Int = 0,
)
