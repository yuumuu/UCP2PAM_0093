package com.example.ternakku.ui.state

import com.example.ternakku.data.model.HewanStatus

/**
 * Representasi state umum operasi asinkron pada layar UI.
 */
sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

/**
 * Pilihan filter status katalog ternak pada layar daftar.
 */
enum class StatusFilter(val label: String, val apiValue: String?) {
    SEMUA("Semua", null),
    TERSEDIA("Tersedia", HewanStatus.TERSEDIA),
    TERJUAL("Terjual", HewanStatus.TERJUAL)
}
