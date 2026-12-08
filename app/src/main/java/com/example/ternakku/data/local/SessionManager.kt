package com.example.ternakku.data.local

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Penyalur event global ketika server menolak request terproteksi (401/403),
 * sehingga NavGraph dapat mengarahkan pengguna kembali ke layar Login.
 */
class SessionManager {

    private val _unauthorizedEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val unauthorizedEvents: SharedFlow<String> = _unauthorizedEvents.asSharedFlow()

    fun notifyUnauthorized(
        message: String = "Sesi Anda telah berakhir. Silakan login kembali."
    ) {
        _unauthorizedEvents.tryEmit(message)
    }
}
