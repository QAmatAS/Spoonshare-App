package com.example.mapboxtestapp.data.remote

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

/**
 * Adds `Authorization: Bearer <token>` to every request except login/register, and
 * reports a `401` from any other endpoint so the session layer can sign the user out.
 *
 * A bad token on `/api/login` is just a wrong password, not an expired session, which is
 * why those two endpoints are excluded.
 */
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
