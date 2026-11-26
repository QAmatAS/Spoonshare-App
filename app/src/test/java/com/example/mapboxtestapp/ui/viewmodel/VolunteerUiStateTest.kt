package com.example.mapboxtestapp.ui.viewmodel

import com.example.mapboxtestapp.data.model.VolunteerSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure helpers behind [VolunteerViewModel]. */
class VolunteerUiStateTest {

    private val summary = VolunteerSummary(total = 4, pending = 2, approved = 1, rejected = 1)

    @Test
    fun `approving moves one from pending to approved`() {
        assertEquals(
            VolunteerSummary(total = 4, pending = 1, approved = 2, rejected = 1),
            summary.afterReview(wasApproved = true),
        )
    }

    @Test
    fun `rejecting moves one from pending to rejected`() {
        assertEquals(
            VolunteerSummary(total = 4, pending = 1, approved = 1, rejected = 2),
            summary.afterReview(wasApproved = false),
        )
    }

    @Test
    fun `pending never goes below zero`() {
        val empty = VolunteerSummary(total = 1, pending = 0, approved = 1)

        assertEquals(0, empty.afterReview(wasApproved = true).pending)
    }

    @Test
    fun `state is reset only when one signed-in user is replaced`() {
        assertFalse(shouldResetFor(previousUserId = null, currentUserId = "usr_a"))
        assertFalse(shouldResetFor(previousUserId = "usr_a", currentUserId = "usr_a"))
        assertTrue(shouldResetFor(previousUserId = "usr_a", currentUserId = "usr_b"))
        assertTrue(shouldResetFor(previousUserId = "usr_a", currentUserId = null))
        assertFalse(shouldResetFor(previousUserId = null, currentUserId = null))
    }

    @Test
    fun `a fresh state is idle and empty`() {
        val state = VolunteerUiState()

        assertFalse(state.isLoading)
        assertFalse(state.isSubmitting)
        assertFalse(state.mineLoaded)
        assertNull(state.mine)
        assertNull(state.formError)
        assertTrue(state.queue.isEmpty())
        assertEquals(VolunteerSummary(), state.summary)
    }
}
