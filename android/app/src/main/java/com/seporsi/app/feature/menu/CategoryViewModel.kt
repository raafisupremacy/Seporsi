package com.seporsi.app.feature.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.dto.CategoryDto
import com.seporsi.app.core.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryUiState(
    val categories: List<CategoryDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val inputName: String = "",
    val editingCategoryId: Long? = null,
    val error: String? = null,
)

class CategoryViewModel(
    private val repository: CategoryRepository,
    private val sessionStore: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    fun load() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.list()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, categories = result.data) }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    fun onInputNameChange(value: String) {
        _uiState.update { it.copy(inputName = value, error = null) }
    }

    fun startEdit(category: CategoryDto) {
        _uiState.update {
            it.copy(
                editingCategoryId = category.id,
                inputName = category.name,
                error = null,
            )
        }
    }

    fun cancelEdit() {
        _uiState.update { it.copy(editingCategoryId = null, inputName = "", error = null) }
    }

    fun save() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val trimmed = current.inputName.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(error = "Nama kategori wajib diisi") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, error = null) }

        viewModelScope.launch {
            val editId = current.editingCategoryId
            val result = if (editId == null) {
                repository.create(trimmed)
            } else {
                repository.update(editId, trimmed)
            }

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, inputName = "", editingCategoryId = null)
                    }
                    load()
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    val msg = result.fieldErrors["name"]?.firstOrNull() ?: result.message
                    _uiState.update { it.copy(isSubmitting = false, error = msg) }
                }
            }
        }
    }

    fun delete(category: CategoryDto) {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true, error = null) }

        viewModelScope.launch {
            when (val result = repository.delete(category.id)) {
                is ApiResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            categories = state.categories.filterNot { it.id == category.id },
                        )
                    }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    _uiState.update { it.copy(isSubmitting = false, error = result.message) }
                }
            }
        }
    }
}
