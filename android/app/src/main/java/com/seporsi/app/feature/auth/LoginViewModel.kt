package com.seporsi.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.session.SessionManager
import com.seporsi.app.core.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val loggedIn: Boolean = false,
)

class LoginViewModel(
    private val repository: AuthRepository,
    private val sessionStore: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    // Dipanggil saat kembali dari halaman Daftar: pesan error dan isian lama tidak relevan lagi.
    fun resetForm() {
        _uiState.value = LoginUiState()
    }

    fun submit() {
        val current = _uiState.value
        if (current.isLoading) return

        val emailError = Validators.email(current.email)
        val passwordError = Validators.required(current.password, "Password")

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(emailError = emailError, passwordError = passwordError, errorMessage = null)
            }
            return
        }

        _uiState.update {
            it.copy(isLoading = true, emailError = null, passwordError = null, errorMessage = null)
        }

        viewModelScope.launch {
            when (val result = repository.login(current.email, current.password)) {
                is ApiResult.Success -> {
                    sessionStore.save(result.data.token, result.data.user)
                    _uiState.update { it.copy(isLoading = false, loggedIn = true) }
                }
                is ApiResult.Failure -> {
                    val serverEmailError = result.fieldErrors["email"]?.firstOrNull()
                    val serverPasswordError = result.fieldErrors["password"]?.firstOrNull()
                    val bannerMessage = if (serverEmailError == null && serverPasswordError == null) {
                        result.message
                    } else {
                        null
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailError = serverEmailError,
                            passwordError = serverPasswordError,
                            errorMessage = bannerMessage,
                        )
                    }
                }
            }
        }
    }
}
