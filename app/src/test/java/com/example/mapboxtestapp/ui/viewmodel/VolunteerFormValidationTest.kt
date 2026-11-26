package com.example.mapboxtestapp.ui.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Client-side rules of the "Daftar Volunteer" form. */
class VolunteerFormValidationTest {

    private fun check(
        name: String = "Maya Lin",
        whatsapp: String = "+6281234567890",
        email: String = "maya@example.com",
        hasKtp: Boolean = true,
    ) = validateVolunteerForm(name, whatsapp, email, hasKtp)

    @Test
    fun `a complete form is valid`() {
        assertNull(check())
    }

    @Test
    fun `common whatsapp spellings are accepted`() {
        assertNull(check(whatsapp = "081234567890"))
        assertNull(check(whatsapp = "0812-3456-7890"))
        assertNull(check(whatsapp = "+62 812 3456 7890"))
        assertNull(check(whatsapp = "6281234567890"))
        assertNull(check(whatsapp = "(0812) 3456.7890"))
    }

    @Test
    fun `bad whatsapp numbers are rejected`() {
        assertNotNull(check(whatsapp = ""))
        assertNotNull(check(whatsapp = "1234567"))
        assertNotNull(check(whatsapp = "08123abc4567"))
        assertNotNull(check(whatsapp = "+62812345678901234"))
    }

    @Test
    fun `name length is limited to 2 to 100 characters`() {
        assertEquals("Nama lengkap minimal 2 karakter", check(name = " A "))
        assertEquals("Nama lengkap minimal 2 karakter", check(name = ""))
        assertNull(check(name = "Al"))
        assertEquals("Nama lengkap maksimal 100 karakter", check(name = "a".repeat(101)))
    }

    @Test
    fun `email must look like an address`() {
        assertEquals("Email tidak valid", check(email = ""))
        assertEquals("Email tidak valid", check(email = "maya"))
        assertEquals("Email tidak valid", check(email = "maya@example"))
        assertEquals("Email tidak valid", check(email = "ma ya@example.com"))
        assertNull(check(email = "  Maya@Example.com "))
    }

    @Test
    fun `ktp photo is required and checked last`() {
        assertEquals("Foto KTP wajib dipilih", check(hasKtp = false))
        assertEquals("Nama lengkap minimal 2 karakter", check(name = "", hasKtp = false))
    }
}
