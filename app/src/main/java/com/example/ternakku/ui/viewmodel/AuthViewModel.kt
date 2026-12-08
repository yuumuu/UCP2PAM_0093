package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.local.SessionState
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.util.Validators
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State form untuk layar Login.
 */
data class LoginFormState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

/**
 * State form untuk layar Register.
 */
data class RegisterFormState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Event navigasi satu kali setelah operasi autentikasi berhasil.
 */
sealed interface AuthEvent {
    data object LoginSuccess : AuthEvent
    data class RegisterSuccess(val message: String) : AuthEvent
}

/**
 * ViewModel pengelola sesi, login, registrasi, dan logout pengguna.
 */
class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = authRepository.sessionState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SessionState.Loading
    )

    private val _loginState = MutableStateFlow(LoginFormState())
    val loginState: StateFlow<LoginFormState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterFormState())
    val registerState: StateFlow<RegisterFormState> = _registerState.asStateFlow()

    private val _events = MutableSharedFlow<AuthEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<AuthEvent> = _events.asSharedFlow()

    fun onLoginEmailChange(value: String) {
        _loginState.update {
            it.copy(email = value, emailError = null, errorMessage = null)
        }
    }

    fun onLoginPasswordChange(value: String) {
        _loginState.update {
            it.copy(password = value, passwordError = null, errorMessage = null)
        }
    }

    fun setLoginInfoMessage(message: String) {
        _loginState.update {
            it.copy(infoMessage = message, errorMessage = null, isLoading = false)
        }
    }

    fun clearLoginMessages() {
        _loginState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    fun login() {
        val current = _loginState.value
        if (current.isLoading) return

        val emailError = Validators.validateEmail(current.email)
        val passwordError = Validators.validateLoginPassword(current.password)

        if (emailError != null || passwordError != null) {
            _loginState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    errorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _loginState.update {
                it.copy(isLoading = true, errorMessage = null, infoMessage = null)
            }
            authRepository.login(current.email, current.password)
                .onSuccess {
                    _loginState.value = LoginFormState()
                    _events.tryEmit(AuthEvent.LoginSuccess)
                }
                .onFailure { error ->
                    _loginState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Login gagal. Silakan coba lagi."
                        )
                    }
                }
        }
    }

    fun onRegisterUsernameChange(value: String) {
        _registerState.update {
            it.copy(username = value, usernameError = null, errorMessage = null)
        }
    }

    fun onRegisterEmailChange(value: String) {
        _registerState.update {
            it.copy(email = value, emailError = null, errorMessage = null)
        }
    }

    fun onRegisterPasswordChange(value: String) {
        _registerState.update {
            it.copy(password = value, passwordError = null, errorMessage = null)
        }
    }

    fun clearRegisterMessages() {
        _registerState.update { it.copy(errorMessage = null) }
    }

    fun register() {
        val current = _registerState.value
        if (current.isLoading) return

        val usernameError = Validators.validateUsername(current.username)
        val emailError = Validators.validateEmail(current.email)
        val passwordError = Validators.validateRegisterPassword(current.password)

        if (usernameError != null || emailError != null || passwordError != null) {
            _registerState.update {
                it.copy(
                    usernameError = usernameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    errorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _registerState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.register(current.username, current.email, current.password)
                .onSuccess {
                    val registeredEmail = current.email.trim()
                    _registerState.value = RegisterFormState()
                    _loginState.update {
                        it.copy(
                            email = registeredEmail,
                            password = "",
                            errorMessage = null,
                            infoMessage = "Registrasi berhasil! Silakan login dengan akun Anda."
                        )
                    }
                    _events.tryEmit(AuthEvent.RegisterSuccess("Registrasi berhasil"))
                }
                .onFailure { error ->
                    _registerState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Registrasi gagal. Silakan coba lagi."
                        )
                    }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _loginState.value = LoginFormState(
                infoMessage = "Anda telah keluar dari akun."
            )
        }
    }

    companion object {
        fun provideFactory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(authRepository) as T
                }
            }
    }
}
