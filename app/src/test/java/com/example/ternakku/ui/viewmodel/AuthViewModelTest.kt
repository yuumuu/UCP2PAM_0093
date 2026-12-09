package com.example.ternakku.ui.viewmodel

import com.example.ternakku.data.local.SessionState
import com.example.ternakku.data.local.UserSession
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.model.UserDto
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `login with invalid input sets field errors without calling repository`() {
        val fakeRepo = FakeAuthRepository()
        val viewModel = AuthViewModel(fakeRepo)

        viewModel.onLoginEmailChange("bukan-email")
        viewModel.onLoginPasswordChange("")
        viewModel.login()

        assertNotNull(viewModel.loginState.value.emailError)
        assertNotNull(viewModel.loginState.value.passwordError)
        assertEquals(0, fakeRepo.loginCalls)
    }

    @Test
    fun `login success emits LoginSuccess and updates sessionState`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val viewModel = AuthViewModel(fakeRepo)
        val events = mutableListOf<AuthEvent>()
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { events.add(it) }
        }

        viewModel.onLoginEmailChange("user@ternakku.id")
        viewModel.onLoginPasswordChange("password123")
        viewModel.login()

        assertEquals(1, fakeRepo.loginCalls)
        assertTrue(events.contains(AuthEvent.LoginSuccess))
        assertTrue(viewModel.sessionState.value is SessionState.Authenticated)
        job.cancel()
    }

    @Test
    fun `register failure sets errorMessage on registerState`() = runTest {
        val fakeRepo = FakeAuthRepository(registerFailureMessage = "Email sudah digunakan")
        val viewModel = AuthViewModel(fakeRepo)

        viewModel.onRegisterUsernameChange("peternak1")
        viewModel.onRegisterEmailChange("dup@ternakku.id")
        viewModel.onRegisterPasswordChange("password123")
        viewModel.register()

        assertEquals("Email sudah digunakan", viewModel.registerState.value.errorMessage)
    }

    @Test
    fun `logout clears session and sets infoMessage`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val viewModel = AuthViewModel(fakeRepo)
        viewModel.onLoginEmailChange("user@ternakku.id")
        viewModel.onLoginPasswordChange("password123")
        viewModel.login()

        viewModel.logout()

        assertTrue(viewModel.sessionState.value is SessionState.Unauthenticated)
        assertNotNull(viewModel.loginState.value.infoMessage)
    }

    private class FakeAuthRepository(
        private val registerFailureMessage: String? = null
    ) : AuthRepository {
        private val _session = MutableStateFlow<SessionState>(SessionState.Unauthenticated)
        override val sessionState: Flow<SessionState> = _session
        var loginCalls = 0

        override suspend fun login(email: String, password: String): Result<LoginResponse> {
            loginCalls++
            val user = UserDto(id = "u-1", username = "peternak1")
            _session.value = SessionState.Authenticated(
                UserSession(token = "jwt-token", userId = user.id, username = user.username)
            )
            return Result.success(LoginResponse(message = "Login Berhasil", token = "jwt-token", user = user))
        }

        override suspend fun register(
            username: String,
            email: String,
            password: String
        ): Result<RegisterResponse> {
            return if (registerFailureMessage != null) {
                Result.failure(IllegalStateException(registerFailureMessage))
            } else {
                Result.success(
                    RegisterResponse(
                        message = "Registrasi Berhasil",
                        data = UserDto(id = "u-2", username = username, email = email)
                    )
                )
            }
        }

        override suspend fun logout() {
            _session.value = SessionState.Unauthenticated
        }
    }
}
