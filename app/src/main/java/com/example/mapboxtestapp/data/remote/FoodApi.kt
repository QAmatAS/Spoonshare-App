package com.example.mapboxtestapp.data.remote

import com.example.mapboxtestapp.data.remote.dto.FoodListResponse
import retrofit2.http.GET

/**
 * Retrofit description of the backend food endpoints.
 *
 * Base URL comes from [ApiClient] (BuildConfig.API_BASE_URL).
 */
interface FoodApi {

    /** `GET /api/foods` - every listing with its location and verification state. */
    @GET("api/foods")
    suspend fun getFoodListings(): FoodListResponse
}
