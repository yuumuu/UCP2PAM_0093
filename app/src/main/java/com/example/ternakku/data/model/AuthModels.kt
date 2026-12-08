package com.example.ternakku.data.model

/**
 * Payload request untuk login pengguna via POST /api/v1/auth/login.
 */
data class LoginRequest(
    val email: String,
    val password: String
)

/**
 * Payload request untuk registrasi akun baru via POST /api/v1/auth/register.
 */
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

/**
 * Representasi ringkas pengguna dari respons login maupun register.
 */
data class UserDto(
    val id: String,
    val username: String,
    val email: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/**
 * Respons sukses login berisi token JWT dan data pengguna.
 */
data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserDto
)

/**
 * Respons sukses registrasi pengguna baru (201 Created).
 */
data class RegisterResponse(
    val message: String,
    val data: UserDto
)
