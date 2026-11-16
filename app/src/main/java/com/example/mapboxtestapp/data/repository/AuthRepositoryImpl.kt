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

/**
 * [AuthRepository] backed by the real REST API at BuildConfig.API_BASE_URL.
 *
 * - `login`    -> POST /api/login
 * - `register` -> POST /api/users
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

    /**
     * Runs [request] and converts any network/HTTP failure into [AuthResult.Error]
     * so the ViewModel never has to deal with exceptions.
     */
    private suspend fun runAuthRequest(request: suspend () -> AuthResult): AuthResult =
        try {
            request()
        } catch (e: HttpException) {
            AuthResult.Error(e.toReadableMessage())
        } catch (e: IOException) {
            AuthResult.Error(
                "Tidak dapat terhubung ke server. Periksa koneksi Wi-Fi dan pastikan backend berjalan."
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
        val userId = id ?: return null
        val userEmail = email ?: return null

        return User(
            id = userId,
            name = name.orEmpty(),
            email = userEmail,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
    }
}
