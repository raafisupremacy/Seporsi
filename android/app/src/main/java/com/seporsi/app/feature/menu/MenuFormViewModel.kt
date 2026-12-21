package com.seporsi.app.feature.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.dto.CategoryDto
import com.seporsi.app.core.session.SessionManager
import com.seporsi.app.core.util.Rupiah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class MenuFormUiState(
    val isEdit: Boolean = false,
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val categories: List<CategoryDto> = emptyList(),
    val name: String = "",
    val price: String = "",
    val categoryId: Long? = null,
    val description: String = "",
    val isAvailable: Boolean = true,
    val existingImageUrl: String? = null,
    val pickedImageFile: File? = null,
    val nameError: String? = null,
    val priceError: String? = null,
    val categoryError: String? = null,
    val errorMessage: String? = null,
    val isSubmitting: Boolean = false,
    val finished: Boolean = false,
)

class MenuFormViewModel(
    private val productId: Long?,
    private val menuRepository: MenuRepository,
    private val categoryRepository: CategoryRepository,
    private val sessionStore: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuFormUiState(isEdit = productId != null))
    val uiState: StateFlow<MenuFormUiState> = _uiState.asStateFlow()

    private var formLoaded = false

    fun load() {
        // Layar memanggil load() lagi saat HP diputar; isian pengguna tidak boleh tertimpa.
        if (formLoaded) return
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            val catResult = categoryRepository.list()
            if (catResult is ApiResult.Failure) {
                if (catResult.code == 401) sessionStore.clear()
                _uiState.update { it.copy(isLoading = false, loadError = catResult.message) }
                return@launch
            }
            val categories = (catResult as ApiResult.Success).data

            if (productId == null) {
                formLoaded = true
                _uiState.update {
                    it.copy(isLoading = false, categories = categories)
                }
                return@launch
            }

            when (val prodResult = menuRepository.get(productId)) {
                is ApiResult.Success -> {
                    val product = prodResult.data
                    formLoaded = true
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            categories = categories,
                            name = product.name,
                            price = product.price.toString(),
                            categoryId = product.categoryId,
                            description = product.description.orEmpty(),
                            isAvailable = product.isAvailable,
                            existingImageUrl = product.imageUrl,
                        )
                    }
                }
                is ApiResult.Failure -> {
                    if (prodResult.code == 401) sessionStore.clear()
                    _uiState.update { it.copy(isLoading = false, loadError = prodResult.message) }
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null, errorMessage = null) }
    }

    fun onPriceChange(value: String) {
        _uiState.update { it.copy(price = value.filter { it.isDigit() }, priceError = null, errorMessage = null) }
    }

    fun onCategorySelect(id: Long) {
        _uiState.update { it.copy(categoryId = id, categoryError = null, errorMessage = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value, errorMessage = null) }
    }

    fun onAvailabilityChange(value: Boolean) {
        _uiState.update { it.copy(isAvailable = value) }
    }

    fun onImageSelected(file: File?) {
        _uiState.update { it.copy(pickedImageFile = file, errorMessage = null) }
    }

    fun onImageError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun save() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val nameError = if (current.name.trim().isEmpty()) "Nama menu wajib diisi" else null
        val parsedPrice = Rupiah.parse(current.price)
        val priceError = when {
            parsedPrice == null || parsedPrice <= 0L -> "Harga harus lebih dari 0"
            parsedPrice > 10_000_000L -> "Harga maksimal Rp10.000.000"
            else -> null
        }
        val categoryError = if (current.categoryId == null) "Pilih kategori dulu" else null

        if (nameError != null || priceError != null || categoryError != null) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    priceError = priceError,
                    categoryError = categoryError,
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isSubmitting = true,
                nameError = null,
                priceError = null,
                categoryError = null,
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            val form = MenuForm(
                name = current.name.trim(),
                price = parsedPrice.toString(),
                categoryId = current.categoryId,
                description = current.description.trim(),
                isAvailable = current.isAvailable,
            )
            when (val result = menuRepository.save(productId, form, current.pickedImageFile)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, finished = true) }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    val serverName = result.fieldErrors["name"]?.firstOrNull()
                    val serverPrice = result.fieldErrors["price"]?.firstOrNull()
                    val serverCat = result.fieldErrors["category_id"]?.firstOrNull()
                    val serverImg = result.fieldErrors["image"]?.firstOrNull()
                    val hasInline = serverName != null || serverPrice != null || serverCat != null
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            nameError = serverName,
                            priceError = serverPrice,
                            categoryError = serverCat,
                            errorMessage = serverImg ?: if (hasInline) null else result.message,
                        )
                    }
                }
            }
        }
    }

    fun delete() {
        val id = productId ?: return
        if (_uiState.value.isSubmitting) return

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

        viewModelScope.launch {
            when (val result = menuRepository.delete(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, finished = true) }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message,
                        )
                    }
                }
            }
        }
    }
}
