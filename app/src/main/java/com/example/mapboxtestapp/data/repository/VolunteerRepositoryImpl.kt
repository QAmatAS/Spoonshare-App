package com.example.mapboxtestapp.data.repository

import com.example.mapboxtestapp.data.mapper.toSummary
import com.example.mapboxtestapp.data.mapper.toVolunteer
import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.data.remote.ApiClient
import com.example.mapboxtestapp.data.remote.VolunteerApi
import com.example.mapboxtestapp.data.remote.dto.VolunteerApplyRequest
import com.example.mapboxtestapp.data.remote.dto.VolunteerReviewRequest
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * [VolunteerRepository] backed by the real REST API.
 *
 * - `getMine`  -> GET   /api/volunteers/me
 * - `apply`    -> POST  /api/volunteers            (multipart: `data` JSON + `ktp` file)
 * - `list`     -> GET   /api/volunteers            (admin)
 * - `review`   -> PATCH /api/volunteers/{id}/review (admin)
 */
class VolunteerRepositoryImpl(
    private val api: VolunteerApi = ApiClient.volunteerApi,
    private val gson: Gson = ApiClient.gson,
) : VolunteerRepository {

    override suspend fun getMine(): VolunteerResult<Volunteer?> =
        runRequest { api.me().data?.toVolunteer() }

    override suspend fun apply(
        fullName: String,
        whatsapp: String,
        email: String,
        ktpFile: File,
    ): VolunteerResult<Volunteer> =
        runRequest {
            val json = gson.toJson(
                VolunteerApplyRequest(
                    fullName = fullName.trim(),
                    whatsapp = whatsapp.trim(),
                    email = email.trim().lowercase(),
                )
            )
            val dataPart = json.toRequestBody(JSON_MEDIA_TYPE)
            val ktpPart = MultipartBody.Part.createFormData(
                "ktp",
                ktpFile.name,
                ktpFile.asRequestBody(JPEG_MEDIA_TYPE),
            )

            requireNotNull(api.apply(dataPart, ktpPart).data?.toVolunteer()) {
                "Respons server tidak berisi data pendaftaran"
            }
        }

    override suspend fun list(
        status: String,
        page: Int,
        limit: Int,
    ): VolunteerResult<VolunteerPage> =
        runRequest {
            val response = api.list(status = status, page = page, limit = limit)

            VolunteerPage(
                summary = response.summary.toSummary(),
                items = response.data.orEmpty().mapNotNull { it.toVolunteer() },
                hasMore = response.hasMore ?: false,
            )
        }

    override suspend fun review(
        id: String,
        approved: Boolean,
        reason: String?,
    ): VolunteerResult<Volunteer> =
        runRequest {
            val body = VolunteerReviewRequest(
                decision = if (approved) Volunteer.STATUS_APPROVED else Volunteer.STATUS_REJECTED,
                reason = if (approved) null else reason?.trim(),
            )

            requireNotNull(api.review(id, body).data?.toVolunteer()) {
                "Respons server tidak berisi data volunteer"
            }
        }

    /** Converts any network/HTTP failure into [VolunteerResult.Error]. */
    private suspend fun <T> runRequest(block: suspend () -> T): VolunteerResult<T> =
        try {
            VolunteerResult.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
            VolunteerResult.Error(volunteerErrorMessage(e.code(), body, gson), e.code())
        } catch (e: IOException) {
            VolunteerResult.Error(VOLUNTEER_OFFLINE_MESSAGE)
        } catch (e: Exception) {
            VolunteerResult.Error(e.message ?: "Terjadi kesalahan tak terduga")
        }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json".toMediaType()
        val JPEG_MEDIA_TYPE = "image/jpeg".toMediaType()
    }
}
