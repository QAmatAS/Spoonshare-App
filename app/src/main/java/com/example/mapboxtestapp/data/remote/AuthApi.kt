package com.example.mapboxtestapp.data.remote

import com.example.mapboxtestapp.data.remote.dto.DataEnvelope
import com.example.mapboxtestapp.data.remote.dto.ApiUser
import com.example.mapboxtestapp.data.remote.dto.LoginRequest
import com.example.mapboxtestapp.data.remote.dto.LoginResponse
import com.example.mapboxtestapp.data.remote.dto.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Retrofit description of the backend authentication endpoints.
 *
 * Base URL comes from [ApiClient] (BuildConfig.API_BASE_URL).
 */
interface AuthApi {

    /** `POST /api/login` - returns a JWT plus the logged in user. */
    @POST("api/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    /** `POST /api/users` - registers a new account. */
    @POST("api/users")
    suspend fun register(@Body body: RegisterRequest): DataEnvelope<ApiUser>
}
