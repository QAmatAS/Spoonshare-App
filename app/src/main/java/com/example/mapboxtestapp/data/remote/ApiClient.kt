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
 * The host is defined once in `app/build.gradle.kts` as `BuildConfig.API_BASE_URL`
 * (default: https://ralwa.honeyotu.my.id/); pass `-PapiBaseUrl=...` to point a build at
 * a LAN server, emulator alias or local `adb reverse` bridge instead.
 *
 * [tokenProvider] and [onUnauthorized] are wired by `AppContainer` once the session
 * layer exists; the defaults keep the object usable from previews/tests.
 */
object ApiClient {

    val gson: Gson = Gson()

    /** Supplies the JWT for outgoing requests; wired by `AppContainer`. */
    @Volatile
    var tokenProvider: () -> String? = { null }

    /** Called when the backend answers 401 to an authenticated endpoint. */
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
