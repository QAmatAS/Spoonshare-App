package com.example.mapboxtestapp.data.model

/**
 * Per-verification counts returned by `GET /api/me/listings` (`summary`).
 *
 * Kept independent of any active filter, so the Donations badges stay stable while the
 * list itself is filtered or while writes are still queued.
 */
data class OwnedListingsSummary(
    val total: Int = 0,
    val pending: Int = 0,
    val approved: Int = 0,
    val rejected: Int = 0,
)
