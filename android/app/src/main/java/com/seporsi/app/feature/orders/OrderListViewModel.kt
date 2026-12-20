package com.seporsi.app.feature.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.OrderDto
import com.seporsi.app.core.session.SessionManager
import com.seporsi.app.core.ui.OrderStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderListUiState(
    val query: String = "",
    val selectedStatus: OrderStatus? = null,
    val content: UiState<List<OrderDto>> = UiState.Loading,
) {
    val empty: Boolean
        get() = (content as? UiState.Success)?.data?.isEmpty() == true

    val emptyTitle: String
        get() = if (query.isNotBlank()) {
            "Tidak ada pesanan untuk \"${query.trim()}\""
        } else {
            "Belum ada pesanan hari ini"
        }
}

class OrderListViewModel(
    private val repository: OrderRepository,
    private val sessionStore: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderListUiState())
    val uiState: StateFlow<OrderListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    fun load() {
        searchJob?.cancel()
        fetchOrders()
    }

    fun selectStatus(status: OrderStatus?) {
        _uiState.update { it.copy(selectedStatus = status) }
        searchJob?.cancel()
        fetchOrders()
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            fetchOrders()
        }
    }

    fun clearSearch() {
        _uiState.update { it.copy(query = "") }
        searchJob?.cancel()
        fetchOrders()
    }

    private fun fetchOrders() {
        loadJob?.cancel()
        val current = _uiState.value
        _uiState.update { it.copy(content = UiState.Loading) }

        loadJob = viewModelScope.launch {
            val result = repository.list(
                status = current.selectedStatus?.api,
                search = current.query.trim().takeIf { it.isNotEmpty() },
            )
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(content = UiState.Success(result.data)) }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) {
                        sessionStore.clear()
                    }
                    _uiState.update { it.copy(content = UiState.Error(result.message)) }
                }
            }
        }
    }
}
