package com.seporsi.app.feature.dashboard

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.DashboardDto
import com.seporsi.app.core.network.dto.StatusCountsDto
import com.seporsi.app.core.network.dto.UserDto
import com.seporsi.app.core.session.Session
import com.seporsi.app.testutil.FakeSessionManager
import com.seporsi.app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeDashboardRepository(
    var nextResult: ApiResult<DashboardDto>,
) : DashboardRepository {
    override suspend fun getDashboard(): ApiResult<DashboardDto> = nextResult
}

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun dashboard_owner_shows_sales() = runTest {
        val owner = UserDto(1, "Ibu Siti", "pemilik@seporsi.test", "owner")
        val session = FakeSessionManager(Session("t", owner))
        val repo = FakeDashboardRepository(
            ApiResult.Success(
                DashboardDto(
                    date = "2026-12-19",
                    ordersToday = 90,
                    completedToday = 86,
                    cancelledToday = 4,
                    statusCounts = StatusCountsDto(pending = 3, processing = 2, ready = 1),
                    salesToday = 1245000,
                ),
                "Ringkasan hari ini",
            )
        )

        val vm = DashboardViewModel(repo, session)
        vm.load()
        advanceUntilIdle()

        val state = vm.uiState.value as UiState.Success
        assertEquals("Rp1.245.000", state.data.salesText)
        assertTrue(state.data.isOwner)
        assertEquals("Sab, 19 Des 2026", state.data.dateLabel)
    }

    @Test
    fun dashboard_employee_has_no_sales() = runTest {
        val employee = UserDto(2, "Andi Pratama", "andi@seporsi.test", "employee")
        val session = FakeSessionManager(Session("t", employee))
        val repo = FakeDashboardRepository(
            ApiResult.Success(
                DashboardDto(
                    date = "2026-12-19",
                    ordersToday = 90,
                    completedToday = 86,
                    cancelledToday = 4,
                    salesToday = null,
                ),
                "Ringkasan hari ini",
            )
        )

        val vm = DashboardViewModel(repo, session)
        vm.load()
        advanceUntilIdle()

        val state = vm.uiState.value as UiState.Success
        assertNull(state.data.salesText)
        assertEquals("Andi", state.data.employeeFirstName)
    }

    @Test
    fun dashboard_error_then_retry() = runTest {
        val owner = UserDto(1, "Ibu Siti", "pemilik@seporsi.test", "owner")
        val session = FakeSessionManager(Session("t", owner))
        val repo = FakeDashboardRepository(
            ApiResult.Failure(0, "Server tidak dapat dihubungi")
        )

        val vm = DashboardViewModel(repo, session)
        vm.load()
        advanceUntilIdle()

        assertTrue(vm.uiState.value is UiState.Error)
        assertEquals("Server tidak dapat dihubungi", (vm.uiState.value as UiState.Error).message)

        repo.nextResult = ApiResult.Success(
            DashboardDto(date = "2026-12-19", salesToday = 50000),
            "Ringkasan hari ini",
        )
        vm.retry()
        assertTrue(vm.uiState.value is UiState.Loading)
        advanceUntilIdle()

        assertTrue(vm.uiState.value is UiState.Success)
    }
}
