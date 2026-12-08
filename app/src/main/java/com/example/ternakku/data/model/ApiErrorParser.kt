package com.example.ternakku.data.model

import com.google.gson.JsonParser
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Parser terpusat untuk mengubah error HTTP backend maupun exception jaringan
 * menjadi pesan bahasa Indonesia yang mudah dipahami pengguna.
 */
object ApiErrorParser {

    /**
     * Mengekstrak pesan error dari objek [Response] Retrofit yang gagal.
     */
    fun parseError(response: Response<*>): String {
        val rawBody = runCatching { response.errorBody()?.string() }.getOrNull()
        return parseErrorBody(rawBody, response.code())
    }

    /**
     * Mem-parse payload JSON error dari backend:
     * 1. Array `errors` (`express-validator` pada POST /api/v1/auth/register)
     * 2. Field `message` (service/controller & middleware JWT)
     * 3. Fallback deskriptif berdasarkan HTTP status code.
     */
    fun parseErrorBody(rawBody: String?, httpCode: Int): String {
        if (!rawBody.isNullOrBlank()) {
            val parsedMessage = runCatching {
                val root = JsonParser.parseString(rawBody).asJsonObject

                if (root.has("errors") && root.get("errors").isJsonArray) {
                    val messages = root.getAsJsonArray("errors")
                        .mapNotNull { element ->
                            if (element.isJsonObject) {
                                element.asJsonObject.get("msg")?.asString?.trim()
                            } else {
                                null
                            }
                        }
                        .filter { it.isNotBlank() }
                        .distinct()

                    if (messages.isNotEmpty()) {
                        return@runCatching messages.joinToString("\n")
                    }
                }

                if (root.has("message") && !root.get("message").isJsonNull) {
                    val msg = root.get("message").asString.trim()
                    if (msg.isNotBlank()) {
                        return@runCatching msg
                    }
                }

                null
            }.getOrNull()

            if (!parsedMessage.isNullOrBlank()) {
                return parsedMessage
            }
        }

        return fallbackMessageForCode(httpCode)
    }

    /**
     * Memetakan exception jaringan atau kesalahan tak terduga menjadi pesan informatif.
     */
    fun parseThrowable(throwable: Throwable): String = when (throwable) {
        is ConnectException ->
            "Tidak dapat terhubung ke server. Pastikan backend berjalan di port 3000."
        is SocketTimeoutException ->
            "Koneksi ke server melebihi batas waktu. Periksa koneksi lalu coba lagi."
        is UnknownHostException ->
            "Alamat server tidak ditemukan. Periksa pengaturan jaringan Anda."
        is IOException ->
            "Terjadi gangguan jaringan saat menghubungi server. Silakan coba lagi."
        else ->
            throwable.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "Terjadi kesalahan yang tidak terduga."
    }

    private fun fallbackMessageForCode(httpCode: Int): String = when (httpCode) {
        400 -> "Permintaan tidak valid. Periksa kembali data yang Anda masukkan."
        401 -> "Sesi tidak valid atau akses ditolak. Silakan login kembali."
        403 -> "Token tidak valid atau telah kadaluarsa. Silakan login kembali."
        404 -> "Data yang diminta tidak ditemukan."
        500 -> "Terjadi kesalahan pada server. Silakan coba beberapa saat lagi."
        503 -> "Layanan server atau database sedang tidak tersedia."
        else -> "Terjadi kesalahan server (kode $httpCode)."
    }
}
