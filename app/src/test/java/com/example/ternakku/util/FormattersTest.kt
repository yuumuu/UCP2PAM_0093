package com.example.ternakku.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class FormattersTest {

    @Test
    fun `formatRupiah formats Indonesian dot grouping`() {
        assertEquals("Rp 25.000.000", Formatters.formatRupiah(25_000_000))
        assertEquals("Rp 500", Formatters.formatRupiah(500))
        assertEquals("Rp 1.250.000", Formatters.formatRupiah(1_250_000))
    }

    @Test
    fun `formatTanggalIndonesia formats ISO date to Indonesian month`() {
        assertEquals("20 Mei 2023", Formatters.formatTanggalIndonesia("2023-05-20"))
        assertEquals("-", Formatters.formatTanggalIndonesia(null))
        assertEquals("-", Formatters.formatTanggalIndonesia(""))
    }

    @Test
    fun `hitungUsiaSingkat computes years and months accurately`() {
        val today = LocalDate.of(2026, 12, 8)
        assertEquals("3 thn 6 bln", Formatters.hitungUsiaSingkat("2023-05-20", today))
        assertEquals("2 bln", Formatters.hitungUsiaSingkat("2026-10-01", today))
        assertNull(Formatters.hitungUsiaSingkat("2027-01-01", today))
    }
}
