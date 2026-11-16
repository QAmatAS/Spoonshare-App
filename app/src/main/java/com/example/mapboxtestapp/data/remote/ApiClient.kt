package com.example.mapboxtestapp.data.remote

import com.example.mapboxtestapp.BuildConfig
import com.google.gson.Gson
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Single Retrofit instance used by the whole app.
 *
 * The host/port is defined once in `app/build.gradle.kts` as
 * `BuildConfig.API_BASE_URL` (default: http://192.168.1.77:3000/).
 */
object ApiClient {

    val gson: Gson = Gson()

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }

    val foodApi: FoodApi by lazy { retrofit.create(FoodApi::class.java) }
}
