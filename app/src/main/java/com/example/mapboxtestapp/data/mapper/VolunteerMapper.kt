package com.example.mapboxtestapp.data.mapper

import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.data.model.VolunteerSummary
import com.example.mapboxtestapp.data.remote.dto.VolunteerDto
import com.example.mapboxtestapp.data.remote.dto.VolunteerSummaryDto
import java.util.Locale

/** Returns `null` for a record without an id, so a broken row never reaches the UI. */
fun VolunteerDto.toVolunteer(): Volunteer? {
    val id = volunteerId?.takeIf { it.isNotBlank() } ?: return null

    return Volunteer(
        id = id,
        userId = userId.orEmpty(),
        fullName = fullName.orEmpty(),
        whatsapp = whatsapp.orEmpty(),
        email = email.orEmpty(),
        status = (status ?: Volunteer.STATUS_PENDING).trim().lowercase(Locale.US),
        ktpUrl = ktpUrl?.takeIf { it.isNotBlank() },
        rejectionReason = review?.rejectionReason?.takeIf { it.isNotBlank() },
        submittedAt = submittedAt,
    )
}

fun VolunteerSummaryDto?.toSummary(): VolunteerSummary =
    if (this == null) {
        VolunteerSummary()
    } else {
        VolunteerSummary(
            total = total ?: 0,
            pending = pending ?: 0,
            approved = approved ?: 0,
            rejected = rejected ?: 0,
        )
    }
