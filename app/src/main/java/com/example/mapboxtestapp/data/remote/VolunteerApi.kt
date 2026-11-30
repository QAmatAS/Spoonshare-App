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

interface VolunteerApi {
    @Multipart
    @POST("api/volunteers")
    suspend fun apply(
        @Part("data") data: RequestBody,
        @Part ktp: MultipartBody.Part,
    ): DataEnvelope<VolunteerDto>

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
