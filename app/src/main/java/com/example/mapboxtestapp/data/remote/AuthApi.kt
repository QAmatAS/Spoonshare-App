package com.example.mapboxtestapp.data.remote

import com.example.mapboxtestapp.data.remote.dto.DataEnvelope
import com.example.mapboxtestapp.data.remote.dto.ApiUser
import com.example.mapboxtestapp.data.remote.dto.LoginRequest
import com.example.mapboxtestapp.data.remote.dto.LoginResponse
import com.example.mapboxtestapp.data.remote.dto.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("api/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("api/register")
    suspend fun register(@Body body: RegisterRequest): DataEnvelope<ApiUser>

    @GET("api/me")
    suspend fun me(): DataEnvelope<ApiUser>
}
