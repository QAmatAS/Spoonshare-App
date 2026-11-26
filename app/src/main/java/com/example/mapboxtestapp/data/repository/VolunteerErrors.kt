package com.example.mapboxtestapp.data.repository

import com.example.mapboxtestapp.data.remote.dto.ErrorEnvelope
import com.google.gson.Gson

internal const val VOLUNTEER_OFFLINE_MESSAGE =
    "Tidak dapat terhubung ke server. Periksa koneksi internet lalu coba lagi."

/**
 * Message to show for an HTTP error: the backend's `{ "error": { "message": ... } }`
 * text when present, otherwise a fallback for the status [code].
 */
internal fun volunteerErrorMessage(code: Int, errorBody: String?, gson: Gson = Gson()): String {
    val serverMessage = runCatching {
        errorBody
            ?.takeIf { it.isNotBlank() }
            ?.let { gson.fromJson(it, ErrorEnvelope::class.java) }
            ?.error?.message
    }.getOrNull()

    if (!serverMessage.isNullOrBlank()) return serverMessage

    return when (code) {
        400 -> "Data yang dikirim tidak valid"
        401 -> "Sesi berakhir. Silakan login lagi."
        403 -> "Akses ditolak untuk akun ini"
        404 -> "Data tidak ditemukan"
        409 -> "Status pendaftaran sudah berubah. Muat ulang lalu coba lagi."
        413 -> "Ukuran foto terlalu besar (maksimal 5 MB)"
        in 500..599 -> "Server sedang bermasalah. Coba lagi nanti."
        else -> "Permintaan gagal (kode $code)"
    }
}
