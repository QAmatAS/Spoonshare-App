package com.example.mapboxtestapp.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.Locale

class PlaceSearchClient(
    private val httpClient: OkHttpClient,
    private val accessToken: String,
) {
    suspend fun search(
        query: String,
        nearLatitude: Double? = null,
        nearLongitude: Double? = null,
    ): List<PlaceResult> {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || accessToken.isBlank()) return emptyList()

        val url = HttpUrl.Builder()
            .scheme("https")
            .host(HOST)
            .addPathSegments(PATH)
            .addQueryParameter("q", trimmed)
            .addQueryParameter("access_token", accessToken)
            .addQueryParameter("language", "id")
            .addQueryParameter("country", "id")
            .addQueryParameter("limit", RESULT_LIMIT.toString())
            .addQueryParameter("auto_complete", "true")
            .apply {
                if (nearLatitude != null && nearLongitude != null) {
                    addQueryParameter(
                        "proximity",
                        String.format(Locale.US, "%.6f,%.6f", nearLongitude, nearLatitude),
                    )
                }
            }
            .build()

        return withContext(Dispatchers.IO) {
            httpClient.newCall(Request.Builder().url(url).get().build()).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                parsePlaces(response.body?.string().orEmpty())
            }
        }
    }

    private companion object {
        const val HOST = "api.mapbox.com"
        const val PATH = "search/searchbox/v1/forward"
        const val RESULT_LIMIT = 6
    }
}
