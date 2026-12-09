package com.example.ternakku.ui.navigation

/**
 * Definisi rute layar aplikasi untuk Jetpack Navigation Compose.
 */
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object HewanList : Screen("hewan_list")

    data object HewanDetail : Screen("hewan_detail/{hewanId}") {
        const val ARG_HEWAN_ID = "hewanId"
        fun createRoute(hewanId: Int): String = "hewan_detail/$hewanId"
    }

    data object HewanForm : Screen("hewan_form?hewanId={hewanId}") {
        const val ARG_HEWAN_ID = "hewanId"
        const val NO_HEWAN_ID = -1

        fun createRoute(hewanId: Int? = null): String = if (hewanId != null) {
            "hewan_form?hewanId=$hewanId"
        } else {
            "hewan_form"
        }
    }
}
