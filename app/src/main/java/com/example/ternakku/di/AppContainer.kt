package com.example.ternakku.di

import android.content.Context
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.AuthRepositoryImpl
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.HewanRepositoryImpl

/**
 * Kontainer Dependency Injection manual untuk menyediakan instance singleton layer data.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val tokenManager: TokenManager by lazy {
        TokenManager(appContext)
    }

    val sessionManager: SessionManager by lazy {
        SessionManager()
    }

    private val apiClient: ApiClient by lazy {
        ApiClient(
            tokenManager = tokenManager,
            sessionManager = sessionManager
        )
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(
            authApiService = apiClient.authApiService,
            tokenManager = tokenManager
        )
    }

    val hewanRepository: HewanRepository by lazy {
        HewanRepositoryImpl(
            hewanApiService = apiClient.hewanApiService
        )
    }
}
