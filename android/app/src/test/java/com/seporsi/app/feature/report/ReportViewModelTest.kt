package com.seporsi.app.feature.report

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.PaymentMethodSummaryDto
import com.seporsi.app.core.network.dto.SalesReportDto
import com.seporsi.app.core.network.dto.TopProductDto
import com.seporsi.app.testutil.FakeSessionManager
import com.seporsi.app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeReportRepository(
    var nextReport: SalesReportDto,
) : ReportRepository {
    val requestedPeriods = mutableListOf<String>()

    override suspend fun getSalesReport(period: String, date: String?): ApiResult<SalesReportDto> {
        requestedPeriods.add(period)
        return ApiResult.Success(nextReport.copy(period = period), "Laporan penjualan")
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleReport = SalesReportDto(
        period = "daily",
        startDate = "2026-12-19",
        endDate = "2026-12-19",
        totalRevenue = 1245000,
        ordersCompleted = 86,
        ordersCancelled = 4,
        topProducts = listOf(
            TopProductDto(1, "Nasi ayam goreng", 32, 480000),
            TopProductDto(6, "Es teh manis", 41, 164000),
        ),
        byPaymentMethod = PaymentMethodSummaryDto(cash = 812000, qris = 301000, transfer = 132000),
        chart = emptyList(),
    )

    @Test
    fun switching_period_requests_report() = runTest {
        val repo = FakeReportRepository(sampleReport)
        val vm = ReportViewModel(repo, FakeSessionManager())

        vm.selectPeriod(ReportPeriod.WEEKLY)
        advanceUntilIdle()

        assertEquals("weekly", repo.requestedPeriods.last())
    }

    @Test
    fun maps_totals_and_payment_rows() = runTest {
        val repo = FakeReportRepository(sampleReport)
        val vm = ReportViewModel(repo, FakeSessionManager())

        vm.load()
        advanceUntilIdle()

        val data = (vm.uiState.value.content as UiState.Success).data
        assertEquals("Rp1.245.000", data.totalRevenueText)
        assertEquals(listOf("Tunai", "QRIS", "Transfer"), data.paymentRows.map { it.label })
        assertEquals("Rp812.000", data.paymentRows[0].amountText)
        assertEquals("Rp301.000", data.paymentRows[1].amountText)
        assertEquals("Rp132.000", data.paymentRows[2].amountText)
    }

    @Test
    fun top_product_first_row_has_star() = runTest {
        val repo = FakeReportRepository(sampleReport)
        val vm = ReportViewModel(repo, FakeSessionManager())

        vm.load()
        advanceUntilIdle()

        val data = (vm.uiState.value.content as UiState.Success).data
        assertTrue(data.topProducts[0].highlight)
        assertFalse(data.topProducts[1].highlight)
    }

    @Test
    fun empty_period_shows_zero_not_error() = runTest {
        val emptyReport = SalesReportDto(
            period = "daily",
            startDate = "2026-12-19",
            endDate = "2026-12-19",
            totalRevenue = 0,
            ordersCompleted = 0,
            ordersCancelled = 0,
            topProducts = emptyList(),
            byPaymentMethod = PaymentMethodSummaryDto(0, 0, 0),
            chart = emptyList(),
        )
        val repo = FakeReportRepository(emptyReport)
        val vm = ReportViewModel(repo, FakeSessionManager())

        vm.load()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.content is UiState.Success)
        val data = (vm.uiState.value.content as UiState.Success).data
        assertEquals("Rp0", data.totalRevenueText)
        assertEquals("Belum ada penjualan pada periode ini", data.emptyMessage)
    }
}
