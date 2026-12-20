package com.seporsi.app.feature.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.ChartPointDto
import com.seporsi.app.core.session.SessionManager
import com.seporsi.app.core.util.DateFormat
import com.seporsi.app.core.util.Rupiah
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ReportPeriod(val api: String, val label: String, val chartTitle: String) {
    DAILY("daily", "Harian", "Penjualan per jam"),
    WEEKLY("weekly", "Mingguan", "Penjualan per hari"),
    MONTHLY("monthly", "Bulanan", "Penjualan per tanggal"),
}

data class TopProductRow(
    val rank: Int,
    val name: String,
    val quantityText: String,
    val revenueText: String,
    val highlight: Boolean,
)

data class PaymentMethodRow(
    val label: String,
    val amountText: String,
)

data class ReportContent(
    val period: ReportPeriod,
    val dateRangeText: String,
    val totalRevenueText: String,
    val ordersCompleted: Int,
    val ordersCancelled: Int,
    val chart: List<ChartPointDto>,
    val topProducts: List<TopProductRow>,
    val paymentRows: List<PaymentMethodRow>,
    val emptyMessage: String?,
)

data class ReportUiState(
    val selectedPeriod: ReportPeriod = ReportPeriod.DAILY,
    val content: UiState<ReportContent> = UiState.Loading,
)

class ReportViewModel(
    private val repository: ReportRepository,
    private val sessionStore: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun load() {
        fetchReport(_uiState.value.selectedPeriod)
    }

    fun selectPeriod(period: ReportPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        fetchReport(period)
    }

    private fun fetchReport(period: ReportPeriod) {
        loadJob?.cancel()
        _uiState.update { it.copy(content = UiState.Loading) }

        loadJob = viewModelScope.launch {
            when (val result = repository.getSalesReport(period = period.api)) {
                is ApiResult.Success -> {
                    val dto = result.data
                    val rangeText = if (dto.startDate == dto.endDate) {
                        DateFormat.dateOnly(dto.startDate)
                    } else {
                        "${DateFormat.dateOnly(dto.startDate)} – ${DateFormat.dateOnly(dto.endDate)}"
                    }

                    val topRows = dto.topProducts.mapIndexed { index, item ->
                        TopProductRow(
                            rank = index + 1,
                            name = item.name,
                            quantityText = "${item.quantity} porsi",
                            revenueText = Rupiah.format(item.revenue),
                            highlight = index == 0,
                        )
                    }

                    val paymentRows = listOf(
                        PaymentMethodRow("Tunai", Rupiah.format(dto.byPaymentMethod.cash)),
                        PaymentMethodRow("QRIS", Rupiah.format(dto.byPaymentMethod.qris)),
                        PaymentMethodRow("Transfer", Rupiah.format(dto.byPaymentMethod.transfer)),
                    )

                    val isEmpty = dto.totalRevenue == 0L && dto.topProducts.isEmpty()

                    _uiState.update {
                        it.copy(
                            content = UiState.Success(
                                ReportContent(
                                    period = period,
                                    dateRangeText = rangeText,
                                    totalRevenueText = Rupiah.format(dto.totalRevenue),
                                    ordersCompleted = dto.ordersCompleted,
                                    ordersCancelled = dto.ordersCancelled,
                                    chart = dto.chart,
                                    topProducts = topRows,
                                    paymentRows = paymentRows,
                                    emptyMessage = if (isEmpty) "Belum ada penjualan pada periode ini" else null,
                                )
                            )
                        )
                    }
                }
                is ApiResult.Failure -> {
                    if (result.code == 401) sessionStore.clear()
                    _uiState.update { it.copy(content = UiState.Error(result.message)) }
                }
            }
        }
    }
}
