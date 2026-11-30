package com.example.mapboxtestapp.data.repository

import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.data.model.VolunteerSummary
import java.io.File

sealed interface VolunteerResult<out T> {
    data class Success<T>(val value: T) : VolunteerResult<T>

    data class Error(val message: String, val code: Int? = null) : VolunteerResult<Nothing>
}

data class VolunteerPage(
    val summary: VolunteerSummary,
    val items: List<Volunteer>,
    val hasMore: Boolean,
)

interface VolunteerRepository {
    suspend fun getMine(): VolunteerResult<Volunteer?>

    suspend fun apply(
        fullName: String,
        whatsapp: String,
        email: String,
        ktpFile: File,
    ): VolunteerResult<Volunteer>

    suspend fun list(
        status: String = Volunteer.STATUS_PENDING,
        page: Int = 1,
        limit: Int = 50,
    ): VolunteerResult<VolunteerPage>

    suspend fun review(
        id: String,
        approved: Boolean,
        reason: String? = null,
    ): VolunteerResult<Volunteer>
}
