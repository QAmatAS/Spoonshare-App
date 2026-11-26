package com.example.mapboxtestapp.ui.viewmodel

import com.example.mapboxtestapp.data.model.FoodItem
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeUiStateTest {

    @Test
    fun `explore listings only include approved listings that are not expired`() {
        val approved = listing(id = "approved", verificationStatus = "approved")
        val approvedUpperCase = listing(id = "approved-upper", verificationStatus = "Approved")
        val approvedFutureExpiry = listing(
            id = "approved-future",
            verificationStatus = "approved",
            expiryTimestamp = "2999-01-01T00:00:00Z",
        )
        val approvedPastExpiry = listing(
            id = "approved-past",
            verificationStatus = "approved",
            expiryTimestamp = "2000-01-01T00:00:00Z",
        )
        val pending = listing(id = "pending", verificationStatus = "pending")
        val rejected = listing(id = "rejected", verificationStatus = "rejected")
        val cancelled = listing(
            id = "cancelled",
            verificationStatus = "approved",
            status = "cancelled",
        )
        val expired = listing(
            id = "expired",
            verificationStatus = "approved",
            status = "expired",
        )

        val state = HomeUiState(
            listings = listOf(
                approved,
                approvedUpperCase,
                approvedFutureExpiry,
                approvedPastExpiry,
                pending,
                rejected,
                cancelled,
                expired,
            ),
        )

        val expected = listOf("approved", "approved-upper", "approved-future")
        assertEquals(expected, state.exploreListings.map { it.id })
        assertEquals(expected, state.filteredListings.map { it.id })
    }

    private fun listing(
        id: String,
        verificationStatus: String,
        status: String = "available",
        expiryTimestamp: String? = null,
    ) = FoodItem(
        id = id,
        title = "Listing $id",
        portionText = "1 porsi",
        category = "Makanan Berat",
        location = "Malang",
        verificationStatus = verificationStatus,
        status = status,
        expiryTimestamp = expiryTimestamp,
    )
}
