package com.example.mapboxtestapp.ui.viewmodel

import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.data.model.VolunteerSummary

data class VolunteerUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val mine: Volunteer? = null,
    val mineLoaded: Boolean = false,
    val mineError: String? = null,
    val formError: String? = null,
    val queue: List<Volunteer> = emptyList(),
    val summary: VolunteerSummary = VolunteerSummary(),
    val queueError: String? = null,
)

internal fun VolunteerSummary.afterReview(wasApproved: Boolean): VolunteerSummary =
    copy(
        pending = (pending - 1).coerceAtLeast(0),
        approved = if (wasApproved) approved + 1 else approved,
        rejected = if (wasApproved) rejected else rejected + 1,
    )

internal fun shouldResetFor(previousUserId: String?, currentUserId: String?): Boolean =
    previousUserId != null && previousUserId != currentUserId
