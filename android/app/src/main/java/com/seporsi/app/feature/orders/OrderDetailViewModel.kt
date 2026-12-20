package com.seporsi.app.feature.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.OrderDto
import com.seporsi.app.core.network.dto.isOwner
import com.seporsi.app.core.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PrimaryAction(
    val label: String,
    val nextStatus: String? = null,
    val openPayment: Boolean = false,
)

data class OrderDetailUiState(
    val content: UiState<OrderDto> = UiState.Loading,
    val canEdit: Boolean = false,
    val canCancel: Boolean = false,
    val canDelete: Boolean = false,
    val primaryAction: PrimaryAction? = null,
    val isSubmitting: Boolean = false,
    val snackbarMessage: String? = null,
    val isSnackbarError: Boolean = false,
    val paymentSheetOpen: Boolean = false,
    val paymentError: String? = null,
    val deleted: Boolean = false,
)

class OrderDetailViewModel(
    private val orderId: Long,
    private val repository: OrderRepository,
    private val sessionStore: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderDetailUiState())
    val uiState: StateFlow<OrderDetailUiState> = _uiState.asStateFlow()

    private val _primaryAction = MutableStateFlow<PrimaryAction?>(null)
    val primaryAction: StateFlow<PrimaryAction?> = _primaryAction.asStateFlow()

    private var isOwnerCached = false

    fun load() {
        _uiState.update { it.copy(content = UiState.Loading) }
        viewModelScope.launch {
            isOwnerCached = sessionStore.session.first()?.user?.isOwner == true
            when (val result = repository.get(orderId)) {
                is ApiResult.Success -> applyOrder(result.data)
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    _primaryAction.value = null
                    _uiState.update { it.copy(content = UiState.Error(result.message)) }
                }
            }
        }
    }

    fun onPrimaryActionClick() {
        val action = _primaryAction.value ?: return
        if (action.openPayment) {
            _uiState.update { it.copy(paymentSheetOpen = true, paymentError = null) }
            return
        }
        val targetStatus = action.nextStatus ?: return
        updateStatus(targetStatus)
    }

    fun cancelOrder() {
        updateStatus("cancelled")
    }

    private fun updateStatus(status: String) {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            when (val result = repository.updateStatus(orderId, status)) {
                is ApiResult.Success -> {
                    applyOrder(
                        order = result.data,
                        snackbar = result.message.ifBlank { "Status pesanan diperbarui" },
                        isError = false,
                    )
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

    fun deleteOrder() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            when (val result = repository.delete(orderId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, deleted = true) }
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

    fun closePaymentSheet() {
        _uiState.update { it.copy(paymentSheetOpen = false, paymentError = null) }
    }

    fun pay(method: String, amount: Long) {
        val current = _uiState.value
        if (current.isSubmitting) return
        val order = (current.content as? UiState.Success)?.data ?: return

        val amountToSend = if (method == "cash") amount else order.total
        if (method == "cash" && amountToSend < order.total) {
            _uiState.update { it.copy(paymentError = "Nominal kurang dari total") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, paymentError = null) }

        viewModelScope.launch {
            when (val result = repository.pay(orderId, method, amountToSend)) {
                is ApiResult.Success -> {
                    applyOrder(
                        order = result.data,
                        snackbar = result.message.ifBlank { "Pembayaran dicatat. Pesanan selesai." },
                        isError = false,
                        closePayment = true,
                    )
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    val errorMsg = result.fieldErrors["amount"]?.firstOrNull() ?: result.message
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            paymentError = errorMsg,
                        )
                    }
                }
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun applyOrder(
        order: OrderDto,
        snackbar: String? = null,
        isError: Boolean = false,
        closePayment: Boolean = false,
    ) {
        val action = when (order.status) {
            "pending" -> PrimaryAction(label = "Mulai proses", nextStatus = "processing")
            "processing" -> PrimaryAction(label = "Tandai siap diambil", nextStatus = "ready")
            "ready" -> PrimaryAction(label = "Catat pembayaran", openPayment = true)
            else -> null
        }

        _primaryAction.value = action
        _uiState.update { state ->
            state.copy(
                content = UiState.Success(order),
                canEdit = order.status == "pending",
                canCancel = order.status == "pending" || order.status == "processing",
                canDelete = isOwnerCached,
                primaryAction = action,
                isSubmitting = false,
                paymentSheetOpen = if (closePayment) false else state.paymentSheetOpen,
                paymentError = if (closePayment) null else state.paymentError,
                snackbarMessage = snackbar ?: state.snackbarMessage,
                isSnackbarError = if (snackbar != null) isError else state.isSnackbarError,
            )
        }
    }
}
