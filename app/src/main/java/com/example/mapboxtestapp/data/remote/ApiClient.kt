package com.example.mapboxtestapp.data.remote

import com.example.mapboxtestapp.BuildConfig
import com.google.gson.Gson
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    val gson: Gson = Gson()

    @Volatile
    var tokenProvider: () -> String? = { null }

    @Volatile
    var onUnauthorized: () -> Unit = {}

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(
                AuthInterceptor(
                    tokenProvider = { tokenProvider() },
                    onUnauthorized = { onUnauthorized() },
                )
            )
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }

    val foodApi: FoodApi by lazy { retrofit.create(FoodApi::class.java) }

    val volunteerApi: VolunteerApi by lazy { retrofit.create(VolunteerApi::class.java) }
}
