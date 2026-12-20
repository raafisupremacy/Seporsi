package com.seporsi.app.feature.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.dto.CategoryDto
import com.seporsi.app.core.network.dto.ProductDto
import com.seporsi.app.core.session.SessionManager
import com.seporsi.app.core.util.Rupiah
import com.seporsi.app.feature.menu.CategoryRepository
import com.seporsi.app.feature.menu.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderFormUiState(
    val isEdit: Boolean = false,
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val categories: List<CategoryDto> = emptyList(),
    val selectedCategoryId: Long? = null,
    val products: List<ProductDto> = emptyList(),
    val quantities: Map<Long, Int> = emptyMap(),
    val customerName: String = "",
    val customerPhone: String = "",
    val notes: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val savedOrderId: Long? = null,
) {
    val visibleProducts: List<ProductDto>
        get() = if (selectedCategoryId == null) {
            products
        } else {
            products.filter { it.categoryId == selectedCategoryId }
        }

    val totalQuantity: Int
        get() = quantities.values.sum()

    val totalAmount: Long
        get() = quantities.entries.sumOf { (productId, qty) ->
            val price = products.firstOrNull { it.id == productId }?.price ?: 0L
            price * qty
        }

    val totalText: String
        get() = Rupiah.format(totalAmount)
}

class OrderFormViewModel(
    private val orderId: Long?,
    private val menuRepository: MenuRepository,
    private val categoryRepository: CategoryRepository,
    private val orderRepository: OrderRepository,
    private val sessionStore: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderFormUiState(isEdit = orderId != null))
    val uiState: StateFlow<OrderFormUiState> = _uiState.asStateFlow()

    private var formLoaded = false

    fun load() {
        // Layar memanggil load() lagi saat HP diputar; isian pengguna tidak boleh tertimpa.
        if (formLoaded) return
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            val catResult = categoryRepository.list()
            val prodResult = menuRepository.list(search = null, categoryId = null, availableOnly = false)

            if (catResult is ApiResult.Failure) {
                if (catResult.code == 401) sessionStore.clear()
                _uiState.update { it.copy(isLoading = false, loadError = catResult.message) }
                return@launch
            }
            if (prodResult is ApiResult.Failure) {
                if (prodResult.code == 401) sessionStore.clear()
                _uiState.update { it.copy(isLoading = false, loadError = prodResult.message) }
                return@launch
            }

            val categories = (catResult as ApiResult.Success).data
            val products = (prodResult as ApiResult.Success).data

            var quantities = emptyMap<Long, Int>()
            var customerName = ""
            var customerPhone = ""
            var notes = ""

            if (orderId != null) {
                when (val orderResult = orderRepository.get(orderId)) {
                    is ApiResult.Success -> {
                        val order = orderResult.data
                        quantities = order.items.associate { it.productId to it.quantity }
                        customerName = order.customer?.name.orEmpty()
                        customerPhone = order.customer?.phone.orEmpty()
                        notes = order.notes.orEmpty()
                    }
                    is ApiResult.Failure -> {
                        if (orderResult.code == 401) sessionStore.clear()
                        _uiState.update { it.copy(isLoading = false, loadError = orderResult.message) }
                        return@launch
                    }
                }
            }

            formLoaded = true
            _uiState.update {
                it.copy(
                    isLoading = false,
                    loadError = null,
                    categories = categories,
                    products = products,
                    quantities = quantities,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    notes = notes,
                )
            }
        }
    }

    fun selectCategory(categoryId: Long?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun increment(product: ProductDto) {
        if (!product.isAvailable) return
        _uiState.update { state ->
            val current = state.quantities[product.id] ?: 0
            if (current >= 99) return@update state
            state.copy(
                quantities = state.quantities + (product.id to (current + 1)),
                error = null,
            )
        }
    }

    fun decrement(productId: Long) {
        _uiState.update { state ->
            val current = state.quantities[productId] ?: 0
            val next = if (current <= 1) {
                state.quantities - productId
            } else {
                state.quantities + (productId to (current - 1))
            }
            state.copy(quantities = next, error = null)
        }
    }

    fun onCustomerNameChange(value: String) {
        _uiState.update { it.copy(customerName = value, error = null) }
    }

    fun onCustomerPhoneChange(value: String) {
        _uiState.update { it.copy(customerPhone = value, error = null) }
    }

    fun onNotesChange(value: String) {
        _uiState.update { it.copy(notes = value, error = null) }
    }

    fun save() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val items = current.quantities
            .filterValues { it > 0 }
            .map { (productId, qty) -> OrderItemBody(productId = productId, quantity = qty) }

        if (items.isEmpty()) {
            _uiState.update { it.copy(error = "Pilih minimal satu menu") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, error = null) }

        viewModelScope.launch {
            val body = OrderBody(
                customerName = current.customerName.trim().takeIf { it.isNotEmpty() },
                customerPhone = current.customerPhone.trim().takeIf { it.isNotEmpty() },
                notes = current.notes.trim().takeIf { it.isNotEmpty() },
                items = items,
            )

            val result = if (orderId == null) {
                orderRepository.create(body)
            } else {
                orderRepository.update(orderId, body)
            }

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            savedOrderId = result.data.id,
                        )
                    }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) {
                        sessionStore.clear()
                    }
                    val itemErrors = result.fieldErrors["items"]?.joinToString("\n")
                    val firstFieldError = result.fieldErrors.values.flatten().firstOrNull()
                    val displayError = itemErrors ?: firstFieldError ?: result.message
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            error = displayError,
                        )
                    }
                }
            }
        }
    }

    fun onNavigatedAfterSave() {
        _uiState.update { it.copy(savedOrderId = null) }
    }
}
