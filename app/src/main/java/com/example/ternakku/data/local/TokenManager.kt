package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ternakku_session"
)

/**
 * Representasi sesi pengguna yang tersimpan secara lokal di perangkat.
 */
data class UserSession(
    val token: String,
    val userId: String,
    val username: String
)

/**
 * Status pembacaan sesi awal agar navigasi tidak berkedip saat aplikasi baru dibuka.
 */
sealed interface SessionState {
    data object Loading : SessionState
    data object Unauthenticated : SessionState
    data class Authenticated(val session: UserSession) : SessionState
}

/**
 * Mengelola penyimpanan token JWT dan identitas pengguna menggunakan Preferences DataStore.
 */
class TokenManager(private val context: Context) {

    @Volatile
    private var cachedToken: String? = null

    val sessionState: Flow<SessionState> = context.sessionDataStore.data
        .map { prefs ->
            val token = prefs[KEY_TOKEN]
            val userId = prefs[KEY_USER_ID]
            val username = prefs[KEY_USERNAME]
            if (!token.isNullOrBlank() && !userId.isNullOrBlank() && !username.isNullOrBlank()) {
                SessionState.Authenticated(UserSession(token = token, userId = userId, username = username))
            } else {
                SessionState.Unauthenticated
            }
        }
        .onEach { state ->
            cachedToken = (state as? SessionState.Authenticated)?.session?.token
        }

    fun getTokenSync(): String? = cachedToken

    suspend fun saveSession(token: String, userId: String, username: String) {
        cachedToken = token
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USERNAME] = username
        }
    }

    suspend fun clearSession() {
        cachedToken = null
        context.sessionDataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USERNAME)
        }
    }

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("jwt_token")
        val KEY_USER_ID = stringPreferencesKey("user_id")
        val KEY_USERNAME = stringPreferencesKey("username")
    }
}
