package com.example.mapboxtestapp.data.mapper

import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.data.model.VolunteerSummary
import com.example.mapboxtestapp.data.remote.dto.VolunteerDto
import com.example.mapboxtestapp.data.remote.dto.VolunteerReviewDto
import com.example.mapboxtestapp.data.remote.dto.VolunteerSummaryDto
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** DTO -> model mapping of the NGO feature, including the real backend JSON shape. */
class VolunteerMapperTest {

    @Test
    fun `backend json maps to a volunteer`() {
        val json = """
            {
              "volunteer_id": "vol_1a2b3c4d",
              "user_id": "usr_9842a7f1",
              "full_name": "Maya Lin",
              "whatsapp": "+6281234567890",
              "email": "maya@example.com",
              "status": "pending",
              "has_ktp": true,
              "ktp_url": "/api/volunteers/vol_1a2b3c4d/ktp",
              "review": { "reviewed_by": null, "reviewed_at": null, "rejection_reason": null },
              "submitted_at": "2026-11-26T10:00:00.000Z"
            }
        """.trimIndent()

        val volunteer = Gson().fromJson(json, VolunteerDto::class.java).toVolunteer()

        assertEquals(
            Volunteer(
                id = "vol_1a2b3c4d",
                userId = "usr_9842a7f1",
                fullName = "Maya Lin",
                whatsapp = "+6281234567890",
                email = "maya@example.com",
                status = "pending",
                ktpUrl = "/api/volunteers/vol_1a2b3c4d/ktp",
                rejectionReason = null,
                submittedAt = "2026-11-26T10:00:00.000Z",
            ),
            volunteer,
        )
        assertTrue(volunteer!!.isPending)
    }

    @Test
    fun `rejected application keeps the rejection reason`() {
        val dto = VolunteerDto(
            volunteerId = "vol_1",
            status = " Rejected ",
            review = VolunteerReviewDto(rejectionReason = "Foto KTP buram"),
        )

        val volunteer = dto.toVolunteer()!!

        assertEquals("rejected", volunteer.status)
        assertTrue(volunteer.isRejected)
        assertFalse(volunteer.isApproved)
        assertEquals("Foto KTP buram", volunteer.rejectionReason)
    }

    @Test
    fun `record without an id is dropped`() {
        assertNull(VolunteerDto(volunteerId = null, fullName = "Tanpa Id").toVolunteer())
        assertNull(VolunteerDto(volunteerId = "  ").toVolunteer())
    }

    @Test
    fun `missing fields fall back to empty values and pending`() {
        val volunteer = VolunteerDto(volunteerId = "vol_2").toVolunteer()!!

        assertEquals("", volunteer.fullName)
        assertEquals("", volunteer.email)
        assertEquals("pending", volunteer.status)
        assertNull(volunteer.ktpUrl)
        assertNull(volunteer.rejectionReason)
    }

    @Test
    fun `blank ktp url and blank reason become null`() {
        val volunteer = VolunteerDto(
            volunteerId = "vol_3",
            ktpUrl = "",
            review = VolunteerReviewDto(rejectionReason = " "),
        ).toVolunteer()!!

        assertNull(volunteer.ktpUrl)
        assertNull(volunteer.rejectionReason)
    }

    @Test
    fun `summary maps counts and tolerates null`() {
        assertEquals(
            VolunteerSummary(total = 5, pending = 2, approved = 2, rejected = 1),
            VolunteerSummaryDto(total = 5, pending = 2, approved = 2, rejected = 1).toSummary(),
        )
        assertEquals(VolunteerSummary(), (null as VolunteerSummaryDto?).toSummary())
        assertEquals(VolunteerSummary(pending = 3), VolunteerSummaryDto(pending = 3).toSummary())
    }
}
