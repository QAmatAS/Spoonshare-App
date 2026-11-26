package com.example.mapboxtestapp.data.repository

import org.junit.Assert.assertEquals
import org.junit.Test

/** Error text shown to the user for failed NGO requests. */
class VolunteerErrorsTest {

    @Test
    fun `backend message wins over the status fallback`() {
        val body = """{ "error": { "message": "Volunteer application already submitted" } }"""

        assertEquals(
            "Volunteer application already submitted",
            volunteerErrorMessage(409, body),
        )
    }

    @Test
    fun `blank or broken body uses the status fallback`() {
        assertEquals("Status pendaftaran sudah berubah. Muat ulang lalu coba lagi.", volunteerErrorMessage(409, null))
        assertEquals("Status pendaftaran sudah berubah. Muat ulang lalu coba lagi.", volunteerErrorMessage(409, ""))
        assertEquals("Akses ditolak untuk akun ini", volunteerErrorMessage(403, "<html>not json</html>"))
        assertEquals("Akses ditolak untuk akun ini", volunteerErrorMessage(403, """{ "error": { "message": " " } }"""))
    }

    @Test
    fun `fallbacks cover common status codes`() {
        assertEquals("Data yang dikirim tidak valid", volunteerErrorMessage(400, null))
        assertEquals("Sesi berakhir. Silakan login lagi.", volunteerErrorMessage(401, null))
        assertEquals("Data tidak ditemukan", volunteerErrorMessage(404, null))
        assertEquals("Ukuran foto terlalu besar (maksimal 5 MB)", volunteerErrorMessage(413, null))
        assertEquals("Server sedang bermasalah. Coba lagi nanti.", volunteerErrorMessage(502, null))
        assertEquals("Permintaan gagal (kode 418)", volunteerErrorMessage(418, null))
    }
}
