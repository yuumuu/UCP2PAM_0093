package com.example.ternakku.data.remote

import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Kontrak endpoint autentikasi pengguna pada `ternak-be`.
 */
interface AuthApiService {

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>
}
