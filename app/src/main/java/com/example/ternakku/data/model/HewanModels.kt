package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

/**
 * Nilai status ketersediaan ternak yang valid sesuai enum MySQL pada backend.
 */
object HewanStatus {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"

    val ALL: List<String> = listOf(TERSEDIA, TERJUAL)

    fun displayLabel(status: String): String = when (status.lowercase()) {
        TERSEDIA -> "Tersedia"
        TERJUAL -> "Terjual"
        else -> status.replaceFirstChar { it.uppercase() }
    }
}

/**
 * Data hewan ternak yang diterima dari API /api/v1/hewan.
 */
data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/**
 * Payload request untuk menambah atau memperbarui data hewan ternak.
 */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = HewanStatus.TERSEDIA
)

/**
 * Respons daftar katalog hewan (GET /api/v1/hewan).
 */
data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<HewanDto>
)

/**
 * Respons satu item hewan (GET /:id, POST, PUT).
 */
data class HewanSingleResponse(
    val success: Boolean,
    val message: String,
    val data: HewanDto
)

/**
 * Respons umum berupa status sukses dan pesan (misal DELETE /api/v1/hewan/:id).
 */
data class BaseMessageResponse(
    val success: Boolean,
    val message: String
)
