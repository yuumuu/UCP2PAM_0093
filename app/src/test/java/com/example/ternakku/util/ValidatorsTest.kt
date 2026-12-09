package com.example.ternakku.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ValidatorsTest {

    @Test
    fun `validateUsername rejects short or spaced username`() {
        assertNotNull(Validators.validateUsername(""))
        assertNotNull(Validators.validateUsername("ab"))
        assertNotNull(Validators.validateUsername("budi ternak"))
        assertNull(Validators.validateUsername("budi.ternak"))
    }

    @Test
    fun `validateEmail accepts valid email and rejects invalid email`() {
        assertNull(Validators.validateEmail("peternak@ternakku.id"))
        assertNotNull(Validators.validateEmail("bukan-email"))
        assertNotNull(Validators.validateEmail(""))
    }

    @Test
    fun `validateRegisterPassword requires at least 8 characters`() {
        assertNotNull(Validators.validateRegisterPassword("1234567"))
        assertNull(Validators.validateRegisterPassword("12345678"))
    }

    @Test
    fun `validateTanggalLahir allows empty and rejects invalid or future dates`() {
        val today = LocalDate.of(2026, 12, 8)
        assertNull(Validators.validateTanggalLahir("", today))
        assertNull(Validators.validateTanggalLahir("2024-05-20", today))
        assertNotNull(Validators.validateTanggalLahir("20-05-2024", today))
        assertNotNull(Validators.validateTanggalLahir("2026-12-09", today))
    }

    @Test
    fun `validateHarga parses positive integer and rejects zero or non-digits`() {
        assertEquals(25_000_000 to null, Validators.validateHarga("25000000"))
        assertNull(Validators.validateHarga("0").first)
        assertNotNull(Validators.validateHarga("0").second)
        assertNotNull(Validators.validateHarga("abc").second)
    }

    @Test
    fun `validateStatus allows only tersedia and terjual`() {
        assertNull(Validators.validateStatus("tersedia"))
        assertNull(Validators.validateStatus("terjual"))
        assertNotNull(Validators.validateStatus("dipesan"))
    }
}
