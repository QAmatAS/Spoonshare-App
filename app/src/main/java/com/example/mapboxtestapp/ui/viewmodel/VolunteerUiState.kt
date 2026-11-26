package com.example.mapboxtestapp.ui.viewmodel

import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.data.model.VolunteerSummary

/**
 * State of the NGO feature, shared by the user's "Join" tab and the admin "NGO" tab.
 *
 * - Join tab: [mine] is the user's application (`null` = not applied yet). Show the
 *   form only when [mineLoaded] is true and [mine] is `null` or rejected; [mineError]
 *   means the first load failed. [formError] is a submit problem.
 * - Admin tab: [queue] holds the pending applications, [summary] the header counts,
 *   [queueError] a failed load.
 */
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

/**
 * Header counts right after the admin reviewed one pending application, so the numbers
 * move immediately instead of waiting for the next refresh.
 */
internal fun VolunteerSummary.afterReview(wasApproved: Boolean): VolunteerSummary =
    copy(
        pending = (pending - 1).coerceAtLeast(0),
        approved = if (wasApproved) approved + 1 else approved,
        rejected = if (wasApproved) rejected else rejected + 1,
    )

/**
 * The state belongs to one account: when a signed-in user is replaced by another one
 * (or signs out), everything has to be dropped so no one sees the previous user's data.
 */
internal fun shouldResetFor(previousUserId: String?, currentUserId: String?): Boolean =
    previousUserId != null && previousUserId != currentUserId
