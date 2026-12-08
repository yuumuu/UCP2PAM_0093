package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionState
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.ApiErrorParser
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.remote.AuthApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

/**
 * Kontrak repository autentikasi untuk memisahkan ViewModel dari sumber data.
 */
interface AuthRepository {
    val sessionState: Flow<SessionState>
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse>
    suspend fun logout()
}

/**
 * Implementasi [AuthRepository] yang menghubungkan [AuthApiService] dan [TokenManager].
 */
class AuthRepositoryImpl(
    private val authApiService: AuthApiService,
    private val tokenManager: TokenManager
) : AuthRepository {

    override val sessionState: Flow<SessionState> = tokenManager.sessionState

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        val result = executeApiCall(
            call = { authApiService.login(LoginRequest(email = email.trim(), password = password)) },
            mapper = { it }
        )
        result.onSuccess { response ->
            tokenManager.saveSession(
                token = response.token,
                userId = response.user.id,
                username = response.user.username
            )
        }
        return result
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<RegisterResponse> = executeApiCall(
        call = {
            authApiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
        },
        mapper = { it }
    )

    override suspend fun logout() {
        tokenManager.clearSession()
    }
}

/**
 * Helper bersama di layer repository untuk memetakan respons Retrofit dan error jaringan
 * menjadi [Result] tanpa menelan [CancellationException].
 */
internal suspend inline fun <T, R> executeApiCall(
    crossinline call: suspend () -> Response<T>,
    crossinline mapper: (T) -> R
): Result<R> = try {
    val response = call()
    val body = response.body()
    if (response.isSuccessful && body != null) {
        Result.success(mapper(body))
    } else {
        Result.failure(IllegalStateException(ApiErrorParser.parseError(response)))
    }
} catch (ce: CancellationException) {
    throw ce
} catch (t: Throwable) {
    Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t), t))
}
