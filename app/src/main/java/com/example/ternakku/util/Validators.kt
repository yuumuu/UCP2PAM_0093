package com.example.ternakku.util

import com.example.ternakku.data.model.HewanStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * Validasi input di sisi client agar sesuai dengan aturan backend `ternak-be`
 * sekaligus melindungi endpoint hewan yang belum memasang middleware validasi.
 */
object Validators {

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email wajib diisi"
            !EMAIL_REGEX.matches(trimmed) -> "Format email tidak valid"
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? =
        if (password.isEmpty()) "Password wajib diisi" else null

    fun validateUsername(username: String): String? {
        val trimmed = username.trim()
        return when {
            trimmed.isEmpty() -> "Username wajib diisi"
            trimmed.length < 3 -> "Username minimal 3 karakter"
            trimmed.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            else -> null
        }
    }

    fun validateRegisterPassword(password: String): String? = when {
        password.isEmpty() -> "Password wajib diisi"
        password.length < 8 -> "Password minimal 8 karakter"
        else -> null
    }

    fun validateHewanNama(nama: String): String? =
        if (nama.trim().isEmpty()) "Nama hewan wajib diisi" else null

    fun validateHewanJenis(jenis: String): String? =
        if (jenis.trim().isEmpty()) "Jenis hewan wajib diisi" else null

    fun validateTanggalLahir(
        tanggalLahir: String?,
        today: LocalDate = LocalDate.now()
    ): String? {
        val trimmed = tanggalLahir?.trim().orEmpty()
        if (trimmed.isEmpty()) return null

        val parsed = try {
            LocalDate.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: DateTimeParseException) {
            return "Format tanggal lahir harus YYYY-MM-DD"
        }

        return if (parsed.isAfter(today)) {
            "Tanggal lahir tidak boleh melebihi hari ini"
        } else {
            null
        }
    }

    /**
     * Memvalidasi teks harga dan mengembalikan pasangan `(hargaIntValid, pesanError)`.
     */
    fun validateHarga(hargaText: String): Pair<Int?, String?> {
        val cleaned = hargaText.trim().replace(".", "").replace(",", "")
        if (cleaned.isEmpty()) {
            return null to "Harga wajib diisi"
        }
        if (!cleaned.all { it.isDigit() }) {
            return null to "Harga harus berupa angka bulat positif"
        }
        val parsed = cleaned.toIntOrNull()
            ?: return null to "Nominal harga terlalu besar"
        return if (parsed <= 0) {
            null to "Harga harus lebih dari Rp 0"
        } else {
            parsed to null
        }
    }

    fun validateStatus(status: String): String? =
        if (status in HewanStatus.ALL) null else "Status harus 'tersedia' atau 'terjual'"
}
