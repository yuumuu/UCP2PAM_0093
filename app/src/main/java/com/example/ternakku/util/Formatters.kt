package com.example.ternakku.util

import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

/**
 * Helper pemformatan Rupiah, tanggal bahasa Indonesia, dan perkiraan usia ternak.
 */
object Formatters {

    private val BULAN_INDONESIA = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    private val BULAN_SINGKAT = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    private val WIB_ZONE: ZoneId = ZoneId.of("Asia/Jakarta")

    /**
     * Memformat integer harga ke format Rupiah bertitik, misal `25000000` -> `"Rp 25.000.000"`.
     */
    fun formatRupiah(amount: Int): String {
        val sign = if (amount < 0) "-" else ""
        val digits = abs(amount.toLong()).toString()
        val grouped = buildString {
            for (i in digits.indices) {
                if (i > 0 && (digits.length - i) % 3 == 0) {
                    append('.')
                }
                append(digits[i])
            }
        }
        return "${sign}Rp $grouped"
    }

    /**
     * Memformat tanggal ISO `YYYY-MM-DD` ke format Indonesia, misal `"20 Mei 2023"`.
     */
    fun formatTanggalIndonesia(isoDate: String?): String {
        val trimmed = isoDate?.trim().orEmpty()
        if (trimmed.isEmpty()) return "-"
        val date = runCatching { LocalDate.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE) }
            .getOrNull() ?: return trimmed
        val monthName = BULAN_INDONESIA.getOrNull(date.monthValue - 1) ?: return trimmed
        return "${date.dayOfMonth} $monthName ${date.year}"
    }

    /**
     * Menghitung perkiraan usia singkat dari `tanggal_lahir`, misal `"3 thn 6 bln"`.
     */
    fun hitungUsiaSingkat(isoDate: String?, today: LocalDate = LocalDate.now()): String? {
        val trimmed = isoDate?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val birthDate = runCatching { LocalDate.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE) }
            .getOrNull() ?: return null
        if (birthDate.isAfter(today)) return null

        val period = Period.between(birthDate, today)
        return when {
            period.years > 0 && period.months > 0 -> "${period.years} thn ${period.months} bln"
            period.years > 0 -> "${period.years} thn"
            period.months > 0 -> "${period.months} bln"
            else -> "${period.days} hari"
        }
    }

    /**
     * Memformat timestamp ISO-8601 (`createdAt` / `updatedAt`) ke waktu WIB yang ringkas.
     */
    fun formatIsoTimestamp(isoTimestamp: String?): String {
        val trimmed = isoTimestamp?.trim().orEmpty()
        if (trimmed.isEmpty()) return "-"
        val zoned = runCatching {
            Instant.parse(trimmed).atZone(WIB_ZONE)
        }.getOrNull() ?: return trimmed
        val monthShort = BULAN_SINGKAT.getOrNull(zoned.monthValue - 1) ?: ""
        return String.format(
            "%02d %s %04d, %02d:%02d WIB",
            zoned.dayOfMonth,
            monthShort,
            zoned.year,
            zoned.hour,
            zoned.minute
        )
    }
}
