package com.seporsi.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmationError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val registeredMessage: String? = null,
)

class RegisterViewModel(
    private val repository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun onConfirmationChange(value: String) {
        _uiState.update { it.copy(confirmation = value, confirmationError = null, errorMessage = null) }
    }

    fun submit() {
        val current = _uiState.value
        if (current.isLoading) return

        val nameError = Validators.required(current.name, "Nama")
        val emailError = Validators.email(current.email)
        val passwordError = Validators.password(current.password)
        val confirmationError = Validators.passwordConfirmation(current.password, current.confirmation)

        if (nameError != null || emailError != null || passwordError != null || confirmationError != null) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmationError = confirmationError,
                    errorMessage = null,
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isLoading = true,
                nameError = null,
                emailError = null,
                passwordError = null,
                confirmationError = null,
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            when (
                val result = repository.register(
                    name = current.name,
                    email = current.email,
                    password = current.password,
                    confirmation = current.confirmation,
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registeredMessage = result.message.ifBlank {
                                "Akun berhasil dibuat, silakan masuk"
                            },
                        )
                    }
                }
                is ApiResult.Failure -> {
                    val serverNameError = result.fieldErrors["name"]?.firstOrNull()
                    val serverEmailError = result.fieldErrors["email"]?.firstOrNull()
                    val serverPasswordError = result.fieldErrors["password"]?.firstOrNull()
                    val hasFieldErrors =
                        serverNameError != null || serverEmailError != null || serverPasswordError != null
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            nameError = serverNameError,
                            emailError = serverEmailError,
                            passwordError = serverPasswordError,
                            errorMessage = if (hasFieldErrors) null else result.message,
                        )
                    }
                }
            }
        }
    }

    fun onNavigatedToLogin() {
        _uiState.update { it.copy(registeredMessage = null) }
    }
}
