package com.example.mapboxtestapp.ui.viewmodel

private val EMAIL_PATTERN = Regex("^\\S+@\\S+\\.\\S+$")
private val WHATSAPP_PATTERN = Regex("^\\+?[0-9]{8,15}$")
private val WHATSAPP_SEPARATORS = Regex("[\\s().-]")

/**
 * Client-side check of the "Daftar Volunteer" form, mirroring the backend rules so the
 * user gets the message before an upload. The backend stays the source of truth and
 * also normalises the WhatsApp number to `+62...`.
 *
 * @return the first problem as a user-facing message, or `null` when the form is valid.
 */
fun validateVolunteerForm(
    fullName: String,
    whatsapp: String,
    email: String,
    hasKtp: Boolean,
): String? {
    val name = fullName.trim()
    if (name.length < 2) return "Nama lengkap minimal 2 karakter"
    if (name.length > 100) return "Nama lengkap maksimal 100 karakter"

    val phone = whatsapp.replace(WHATSAPP_SEPARATORS, "")
    if (!WHATSAPP_PATTERN.matches(phone)) {
        return "Nomor WhatsApp tidak valid (8-15 digit, contoh +6281234567890)"
    }

    val mail = email.trim()
    if (mail.length > 254 || !EMAIL_PATTERN.matches(mail)) return "Email tidak valid"

    if (!hasKtp) return "Foto KTP wajib dipilih"

    return null
}
