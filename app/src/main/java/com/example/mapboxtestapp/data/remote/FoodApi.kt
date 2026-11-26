package com.example.mapboxtestapp.data.remote

import com.example.mapboxtestapp.data.remote.dto.CreateListingPayload
import com.example.mapboxtestapp.data.remote.dto.DataEnvelope
import com.example.mapboxtestapp.data.remote.dto.FoodListingDto
import com.example.mapboxtestapp.data.remote.dto.FoodListResponse
import com.example.mapboxtestapp.data.remote.dto.MyListingsResponse
import com.example.mapboxtestapp.data.remote.dto.NewListingsResponse
import com.example.mapboxtestapp.data.remote.dto.StatusUpdateRequest
import com.example.mapboxtestapp.data.remote.dto.UpdateListingPayload
import com.example.mapboxtestapp.data.remote.dto.VerifyListingRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit description of the backend food endpoints.
 *
 * Base URL comes from [ApiClient] (BuildConfig.API_BASE_URL).
 */
interface FoodApi {

    /**
     * `GET /api/foods` - explore feed with text search, filters, geo radius and paging.
     *
     * All optional parameters are omitted from the URL when `null`, so the defaults are
     * decided by the backend (limit 20, all non-cancelled/non-rejected listings).
     */
    @GET("api/foods")
    suspend fun getFoods(
        @Query("q") query: String? = null,
        @Query("category") category: String? = null,
        @Query("status") status: String? = null,
        @Query("verification_status") verificationStatus: String? = null,
        @Query("lat") latitude: Double? = null,
        @Query("lng") longitude: Double? = null,
        @Query("radiusKm") radiusKm: Double? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): FoodListResponse

    /**
     * `GET /api/foods/new` - polling feed for nearby notifications.
     *
     * `lat` + `lng` are required by the backend. `since` is the previous response's
     * `server_time`; omit it on the first poll to prime the cursor.
     */
    @GET("api/foods/new")
    suspend fun getNewListings(
        @Query("lat") latitude: Double,
        @Query("lng") longitude: Double,
        @Query("radiusKm") radiusKm: Double = 10.0,
        @Query("since") since: String? = null,
    ): NewListingsResponse

    /**
     * `GET /api/foods/:id` - one listing plus its `contributor` contact block
     * (display name, avatar and phone for the WhatsApp button).
     */
    @GET("api/foods/{id}")
    suspend fun getFoodById(@Path("id") foodId: String): DataEnvelope<FoodListingDto>

    /**
     * `GET /api/me/listings` - the signed-in user's own listings (Donations tab).
     * Unlike the Explore feed this includes rejected and cancelled listings.
     */
    @GET("api/me/listings")
    suspend fun getMyListings(
        @Query("verification_status") verificationStatus: String? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
    ): MyListingsResponse

    /**
     * `POST /api/foods` - multipart create. The listing JSON travels in `data`; photos
     * (max 5, 5 MB each) in `photos`. The contributor comes from the bearer token.
     */
    @Multipart
    @POST("api/foods")
    suspend fun createFood(
        @Part("data") data: RequestBody,
        @Part photos: List<MultipartBody.Part>,
    ): DataEnvelope<FoodListingDto>

    /** `PATCH /api/foods/:id` - replaces `food_details` and `location` wholesale. */
    @PATCH("api/foods/{id}")
    suspend fun updateFood(
        @Path("id") foodId: String,
        @Body body: UpdateListingPayload,
    ): DataEnvelope<FoodListingDto>

    /** `PATCH /api/foods/:id/status` - availability mark, validated by the state machine. */
    @PATCH("api/foods/{id}/status")
    suspend fun updateFoodStatus(
        @Path("id") foodId: String,
        @Body body: StatusUpdateRequest,
    ): DataEnvelope<FoodListingDto>

    /** `PATCH /api/foods/:id/verify` - admin approves or rejects a pending listing. */
    @PATCH("api/foods/{id}/verify")
    suspend fun verifyFood(
        @Path("id") foodId: String,
        @Body body: VerifyListingRequest,
    ): DataEnvelope<FoodListingDto>

    /** `DELETE /api/foods/:id` - owner only; a `404` means it is already gone. */
    @DELETE("api/foods/{id}")
    suspend fun deleteFood(@Path("id") foodId: String): Response<ResponseBody>
}
