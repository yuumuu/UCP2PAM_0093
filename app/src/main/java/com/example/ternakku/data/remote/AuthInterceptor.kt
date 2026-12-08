package com.example.ternakku.data.remote

import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Layer Authorization OkHttp:
 * 1. Menyisipkan header `Authorization: Bearer <token>` pada seluruh endpoint terproteksi.
 * 2. Menangkap respons 401/403 pada endpoint terproteksi untuk menghapus sesi dan memicu redirect ke Login.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath
        val isPublicEndpoint = path.startsWith("/api/v1/auth/") || path == "/health"

        val requestToSend = if (!isPublicEndpoint) {
            val token = tokenManager.getTokenSync()
            if (!token.isNullOrBlank()) {
                originalRequest.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                originalRequest
            }
        } else {
            originalRequest
        }

        val response = chain.proceed(requestToSend)

        if (!isPublicEndpoint && (response.code == 401 || response.code == 403)) {
            runBlocking { tokenManager.clearSession() }
            sessionManager.notifyUnauthorized(
                if (response.code == 403) {
                    "Token tidak valid atau telah kadaluarsa. Silakan login kembali."
                } else {
                    "Sesi Anda telah berakhir. Silakan login kembali."
                }
            )
        }

        return response
    }
}
