package com.example.mapboxtestapp.data.remote

import com.example.mapboxtestapp.data.remote.dto.DataEnvelope
import com.example.mapboxtestapp.data.remote.dto.VolunteerDto
import com.example.mapboxtestapp.data.remote.dto.VolunteerListResponse
import com.example.mapboxtestapp.data.remote.dto.VolunteerReviewRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * NGO / Volunteer endpoints. All of them need the Bearer token (added by
 * `AuthInterceptor`); the list and review calls are admin-only on the backend.
 */
interface VolunteerApi {

    /**
     * `data` is the JSON of `VolunteerApplyRequest`, `ktp` the ID-card photo
     * (JPEG/PNG/WEBP, max 5 MB). A rejected applicant re-applies with the same call.
     */
    @Multipart
    @POST("api/volunteers")
    suspend fun apply(
        @Part("data") data: RequestBody,
        @Part ktp: MultipartBody.Part,
    ): DataEnvelope<VolunteerDto>

    /** `{ "data": null }` when the signed-in user has not applied yet. */
    @GET("api/volunteers/me")
    suspend fun me(): DataEnvelope<VolunteerDto>

    @GET("api/volunteers")
    suspend fun list(
        @Query("status") status: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): VolunteerListResponse

    @PATCH("api/volunteers/{id}/review")
    suspend fun review(
        @Path("id") id: String,
        @Body body: VolunteerReviewRequest,
    ): DataEnvelope<VolunteerDto>
}
