package com.seporsi.app.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.OrderDto
import com.seporsi.app.core.network.dto.isOwner
import com.seporsi.app.core.session.SessionManager
import com.seporsi.app.core.util.DateFormat
import com.seporsi.app.core.util.Rupiah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class DashboardContent(
    val dateLabel: String = "",
    val employeeFirstName: String? = null,
    val isOwner: Boolean = false,
    val salesText: String? = null,
    val ordersToday: Int = 0,
    val completedToday: Int = 0,
    val cancelledToday: Int = 0,
    val pendingCount: Int = 0,
    val processingCount: Int = 0,
    val readyCount: Int = 0,
    val activeOrders: List<OrderDto> = emptyList(),
)

class DashboardViewModel(
    private val repository: DashboardRepository,
    private val sessionStore: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<DashboardContent>>(UiState.Loading)
    val uiState: StateFlow<UiState<DashboardContent>> = _uiState.asStateFlow()

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            val session = sessionStore.session.first()
            val isOwner = session?.user?.isOwner == true
            val firstName = session?.user?.name?.trim()?.split(" ")?.firstOrNull()

            when (val result = repository.getDashboard()) {
                is ApiResult.Success -> {
                    val dto = result.data
                    val salesText = if (isOwner && dto.salesToday != null) {
                        Rupiah.format(dto.salesToday)
                    } else {
                        null
                    }
                    _uiState.value = UiState.Success(
                        DashboardContent(
                            dateLabel = DateFormat.dateOnly(dto.date),
                            employeeFirstName = if (isOwner) null else firstName,
                            isOwner = isOwner,
                            salesText = salesText,
                            ordersToday = dto.ordersToday,
                            completedToday = dto.completedToday,
                            cancelledToday = dto.cancelledToday,
                            pendingCount = dto.statusCounts.pending,
                            processingCount = dto.statusCounts.processing,
                            readyCount = dto.statusCounts.ready,
                            activeOrders = dto.activeOrders,
                        )
                    )
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) {
                        sessionStore.clear()
                    }
                    _uiState.value = UiState.Error(result.message)
                }
            }
        }
    }

    fun retry() = load()
}
