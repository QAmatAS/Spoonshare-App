package com.example.mapboxtestapp.data.remote

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

class AuthInterceptor(
    private val tokenProvider: () -> String?,
    private val onUnauthorized: () -> Unit,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = tokenProvider()
        val isAuthCall = original.isAuthEndpoint()

        val request = if (token.isNullOrBlank() || isAuthCall) {
            original
        } else {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }

        val response = chain.proceed(request)

        if (response.code == 401 && !isAuthCall) {
            onUnauthorized()
        }

        return response
    }

    private fun Request.isAuthEndpoint(): Boolean {
        val path = url.encodedPath
        return path.endsWith("/api/login") || path.endsWith("/api/register")
    }
}
