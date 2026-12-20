package com.seporsi.app.feature.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.UserDto
import com.seporsi.app.core.session.SessionManager
import com.seporsi.app.feature.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserRowItem(
    val user: UserDto,
    val canEdit: Boolean,
)

data class UserManagementUiState(
    val content: UiState<List<UserRowItem>> = UiState.Loading,
    val isSubmitting: Boolean = false,
    val snackbarMessage: String? = null,
    val isSnackbarError: Boolean = false,
)

class UserViewModel(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    private val sessionStore: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserManagementUiState())
    val uiState: StateFlow<UserManagementUiState> = _uiState.asStateFlow()

    fun load() {
        _uiState.update { it.copy(content = UiState.Loading) }
        viewModelScope.launch {
            val selfId = sessionStore.session.first()?.user?.id
            when (val result = userRepository.list()) {
                is ApiResult.Success -> {
                    val rows = result.data.map { user ->
                        UserRowItem(
                            user = user,
                            canEdit = user.id != selfId,
                        )
                    }
                    _uiState.update { it.copy(content = UiState.Success(rows)) }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    _uiState.update { it.copy(content = UiState.Error(result.message)) }
                }
            }
        }
    }

    fun changeRole(userId: Long, newRole: String) {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            when (val result = userRepository.updateRole(userId, newRole)) {
                is ApiResult.Success -> {
                    val updated = result.data
                    val rows = (_uiState.value.content as? UiState.Success)?.data?.map { row ->
                        if (row.user.id == updated.id) row.copy(user = updated) else row
                    }
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            content = if (rows != null) UiState.Success(rows) else state.content,
                            snackbarMessage = result.message.ifBlank { "Peran pengguna diperbarui" },
                            isSnackbarError = false,
                        )
                    }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = result.message,
                            isSnackbarError = true,
                        )
                    }
                }
            }
        }
    }

    fun deleteUser(userId: Long) {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            when (val result = userRepository.delete(userId)) {
                is ApiResult.Success -> {
                    val rows = (_uiState.value.content as? UiState.Success)?.data
                        ?.filterNot { it.user.id == userId }
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            content = if (rows != null) UiState.Success(rows) else state.content,
                            snackbarMessage = result.message.ifBlank { "Pengguna berhasil dihapus" },
                            isSnackbarError = false,
                        )
                    }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = result.message,
                            isSnackbarError = true,
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                authRepository.logout()
            } finally {
                sessionStore.clear()
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
