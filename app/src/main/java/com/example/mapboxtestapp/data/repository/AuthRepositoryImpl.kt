package com.example.mapboxtestapp.data.repository

import com.example.mapboxtestapp.data.model.User
import com.example.mapboxtestapp.data.remote.ApiClient
import com.example.mapboxtestapp.data.remote.AuthApi
import com.example.mapboxtestapp.data.remote.dto.ApiUser
import com.example.mapboxtestapp.data.remote.dto.ErrorEnvelope
import com.example.mapboxtestapp.data.remote.dto.LoginRequest
import com.example.mapboxtestapp.data.remote.dto.RegisterRequest
import retrofit2.HttpException
import java.io.IOException
import java.util.Locale

/**
 * [AuthRepository] backed by the real REST API at BuildConfig.API_BASE_URL.
 *
 * - `login`           -> POST /api/login
 * - `register`        -> POST /api/register
 * - `getCurrentUser`  -> GET /api/me
 *
 * Registration does not return a token: the backend only issues one from `/api/login`,
 * so the session layer logs in right after a successful sign-up.
 */
class AuthRepositoryImpl(
    private val api: AuthApi = ApiClient.authApi,
) : AuthRepository {

    override suspend fun login(email: String, password: String): AuthResult =
        runAuthRequest {
            val response = api.login(
                LoginRequest(
                    email = email.trim().lowercase(),
                    password = password,
                )
            )

            AuthResult.Success(
                user = requireNotNull(response.user?.toUser()) {
                    "Respons server tidak berisi data pengguna"
                },
                token = response.token,
            )
        }

    override suspend fun register(name: String, email: String, password: String): AuthResult =
        runAuthRequest {
            val response = api.register(
                RegisterRequest(
                    name = name.trim(),
                    email = email.trim().lowercase(),
                    password = password,
                )
            )

            AuthResult.Success(
                user = requireNotNull(response.data?.toUser()) {
                    "Respons server tidak berisi data pengguna"
                }
            )
        }

    override suspend fun getCurrentUser(): AuthResult =
        runAuthRequest {
            val response = api.me()

            AuthResult.Success(
                user = requireNotNull(response.data?.toUser()) {
                    "Respons server tidak berisi data pengguna"
                }
            )
        }

    /**
     * Runs [request] and converts any network/HTTP failure into [AuthResult.Error]
     * so the ViewModel never has to deal with exceptions.
     */
    private suspend fun runAuthRequest(request: suspend () -> AuthResult): AuthResult =
        try {
            request()
        } catch (e: HttpException) {
            AuthResult.Error(e.toReadableMessage(), e.code())
        } catch (e: IOException) {
            AuthResult.Error(
                "Tidak dapat terhubung ke server. Periksa koneksi internet lalu coba lagi."
            )
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Terjadi kesalahan tak terduga")
        }

    /** Uses the backend's `{ "error": { "message": ... } }` body when available. */
    private fun HttpException.toReadableMessage(): String {
        val serverMessage = runCatching {
            response()?.errorBody()?.string()
                ?.let { body -> ApiClient.gson.fromJson(body, ErrorEnvelope::class.java) }
                ?.error?.message
        }.getOrNull()

        if (!serverMessage.isNullOrBlank()) return serverMessage

        return when (code()) {
            400 -> "Data yang dikirim tidak valid"
            401 -> "Email atau password salah"
            409 -> "Email sudah terdaftar"
            in 500..599 -> "Server sedang bermasalah. Coba lagi nanti."
            else -> "Permintaan gagal (kode ${code()})"
        }
    }

    private fun ApiUser.toUser(): User? {
        val accountId = id ?: return null
        val accountEmail = email ?: return null
        val info = personalInfo
        val stats = stats
        val accountName = name.orEmpty()

        return User(
            id = accountId,
            name = accountName,
            email = accountEmail,
            userId = userId.orEmpty(),
            role = (role ?: User.ROLE_CONTRIBUTOR).trim().lowercase(Locale.US),
            displayName = info?.displayName?.takeIf { it.isNotBlank() } ?: accountName,
            avatarUrl = info?.avatarUrl.orEmpty(),
            bio = info?.bio.orEmpty(),
            phone = info?.phone.orEmpty(),
            totalSubmitted = stats?.totalSharedSubmitted ?: 0,
            totalApproved = stats?.totalSharedApproved ?: 0,
            rating = stats?.rating ?: 0.0,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
    }
}
