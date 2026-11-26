package com.example.mapboxtestapp.data.repository

import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.data.model.VolunteerSummary
import java.io.File

/** Outcome of a volunteer request; the ViewModel never has to catch exceptions. */
sealed interface VolunteerResult<out T> {
    data class Success<T>(val value: T) : VolunteerResult<T>

    data class Error(val message: String, val code: Int? = null) : VolunteerResult<Nothing>
}

/** One page of the admin queue plus the header counts. */
data class VolunteerPage(
    val summary: VolunteerSummary,
    val items: List<Volunteer>,
    val hasMore: Boolean,
)

/**
 * NGO / Volunteer data source. Online only: there is no Room cache or outbox, because
 * the application carries an ID-card photo and an admin decision must be live.
 */
interface VolunteerRepository {

    /** The signed-in user's own application, or `null` when they have not applied. */
    suspend fun getMine(): VolunteerResult<Volunteer?>

    /** Submits (or re-submits after a rejection) an application with the KTP photo. */
    suspend fun apply(
        fullName: String,
        whatsapp: String,
        email: String,
        ktpFile: File,
    ): VolunteerResult<Volunteer>

    /** Admin: applications with the given status (`pending`, `approved`, `rejected`, `all`). */
    suspend fun list(
        status: String = Volunteer.STATUS_PENDING,
        page: Int = 1,
        limit: Int = 50,
    ): VolunteerResult<VolunteerPage>

    /** Admin: approve, or reject with a mandatory [reason]. */
    suspend fun review(
        id: String,
        approved: Boolean,
        reason: String? = null,
    ): VolunteerResult<Volunteer>
}
