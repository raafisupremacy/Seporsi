package com.seporsi.app.feature.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.CategoryDto
import com.seporsi.app.core.network.dto.ProductDto
import com.seporsi.app.core.network.dto.isOwner
import com.seporsi.app.core.session.SessionManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MenuListUiState(
    val query: String = "",
    val categories: List<CategoryDto> = emptyList(),
    val selectedCategoryId: Long? = null,
    val content: UiState<List<ProductDto>> = UiState.Loading,
    val canManage: Boolean = false,
    val snackbarMessage: String? = null,
    val isSnackbarError: Boolean = false,
)

class MenuListViewModel(
    private val menuRepository: MenuRepository,
    private val categoryRepository: CategoryRepository,
    private val sessionStore: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuListUiState())
    val uiState: StateFlow<MenuListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    fun load() {
        searchJob?.cancel()
        viewModelScope.launch {
            val isOwner = sessionStore.session.first()?.user?.isOwner == true
            _uiState.update { it.copy(canManage = isOwner) }

            when (val catResult = categoryRepository.list()) {
                is ApiResult.Success -> _uiState.update { it.copy(categories = catResult.data) }
                is ApiResult.Failure -> if (catResult.code == 401) sessionStore.clear()
            }
            fetchProducts()
        }
    }

    fun refreshCategoriesAndMenu() {
        load()
    }

    fun selectCategory(categoryId: Long?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        searchJob?.cancel()
        fetchProducts()
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            fetchProducts()
        }
    }

    fun clearSearch() {
        _uiState.update { it.copy(query = "") }
        searchJob?.cancel()
        fetchProducts()
    }

    fun toggleAvailability(product: ProductDto) {
        val currentList = (_uiState.value.content as? UiState.Success)?.data ?: return
        val nextValue = !product.isAvailable

        // Optimistic update so the switch feels immediate.
        val optimisticList = currentList.map {
            if (it.id == product.id) it.copy(isAvailable = nextValue) else it
        }
        _uiState.update { it.copy(content = UiState.Success(optimisticList)) }

        viewModelScope.launch {
            when (val result = menuRepository.setAvailability(product.id, nextValue)) {
                is ApiResult.Success -> {
                    val syncedList = (_uiState.value.content as? UiState.Success)?.data?.map {
                        if (it.id == product.id) result.data else it
                    } ?: optimisticList
                    _uiState.update { it.copy(content = UiState.Success(syncedList)) }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    val revertedList = (_uiState.value.content as? UiState.Success)?.data?.map {
                        if (it.id == product.id) it.copy(isAvailable = product.isAvailable) else it
                    } ?: currentList
                    _uiState.update {
                        it.copy(
                            content = UiState.Success(revertedList),
                            snackbarMessage = result.message,
                            isSnackbarError = true,
                        )
                    }
                }
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun fetchProducts() {
        loadJob?.cancel()
        val state = _uiState.value
        _uiState.update { it.copy(content = UiState.Loading) }

        loadJob = viewModelScope.launch {
            val result = menuRepository.list(
                search = state.query.trim().takeIf { it.isNotEmpty() },
                categoryId = state.selectedCategoryId,
                availableOnly = false,
            )
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(content = UiState.Success(result.data)) }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    _uiState.update { it.copy(content = UiState.Error(result.message)) }
                }
            }
        }
    }
}
