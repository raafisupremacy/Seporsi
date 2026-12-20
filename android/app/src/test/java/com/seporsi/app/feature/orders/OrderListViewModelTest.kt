package com.seporsi.app.feature.orders

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.dto.OrderDto
import com.seporsi.app.core.ui.OrderStatus
import com.seporsi.app.testutil.FakeSessionManager
import com.seporsi.app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeOrderRepository(
    var listResult: ApiResult<List<OrderDto>> = ApiResult.Success(emptyList(), "Daftar pesanan"),
) : OrderRepository {
    val listCalls = mutableListOf<Pair<String?, String?>>()

    override suspend fun list(
        status: String?,
        search: String?,
        date: String?,
    ): ApiResult<List<OrderDto>> {
        listCalls.add(status to search)
        return listResult
    }

    override suspend fun get(id: Long): ApiResult<OrderDto> = ApiResult.Failure(404, "Data tidak ditemukan")
    override suspend fun create(body: OrderBody): ApiResult<OrderDto> = ApiResult.Failure(500, "err")
    override suspend fun update(id: Long, body: OrderBody): ApiResult<OrderDto> = ApiResult.Failure(500, "err")
    override suspend fun updateStatus(id: Long, status: String): ApiResult<OrderDto> = ApiResult.Failure(500, "err")
    override suspend fun delete(id: Long): ApiResult<Unit> = ApiResult.Success(Unit, "ok")
    override suspend fun pay(id: Long, method: String, amount: Long): ApiResult<OrderDto> = ApiResult.Failure(500, "err")
}

@OptIn(ExperimentalCoroutinesApi::class)
class OrderListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun filter_chip_passes_status() = runTest {
        val repo = FakeOrderRepository()
        val vm = OrderListViewModel(repo, FakeSessionManager())

        vm.selectStatus(OrderStatus.READY)
        advanceUntilIdle()

        assertEquals(1, repo.listCalls.size)
        assertEquals("ready", repo.listCalls.last().first)
    }

    @Test
    fun search_is_debounced_300ms() = runTest {
        val repo = FakeOrderRepository()
        val vm = OrderListViewModel(repo, FakeSessionManager())

        vm.onQueryChange("r")
        advanceTimeBy(50)
        vm.onQueryChange("ri")
        advanceTimeBy(50)
        vm.onQueryChange("rina")
        advanceTimeBy(299)
        assertEquals(0, repo.listCalls.size)

        advanceTimeBy(1)
        advanceUntilIdle()
        assertEquals(1, repo.listCalls.size)
        assertEquals("rina", repo.listCalls.last().second)
    }

    @Test
    fun empty_result_shows_empty_state_with_query() = runTest {
        val repo = FakeOrderRepository(ApiResult.Success(emptyList(), "Daftar pesanan"))
        val vm = OrderListViewModel(repo, FakeSessionManager())

        vm.onQueryChange("Joko")
        advanceTimeBy(300)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.empty)
        assertEquals("Tidak ada pesanan untuk \"Joko\"", vm.uiState.value.emptyTitle)
    }

    @Test
    fun clear_search_reloads() = runTest {
        val repo = FakeOrderRepository()
        val vm = OrderListViewModel(repo, FakeSessionManager())

        vm.onQueryChange("Joko")
        advanceTimeBy(300)
        advanceUntilIdle()

        vm.clearSearch()
        advanceUntilIdle()

        assertEquals("", vm.uiState.value.query)
        assertNull(repo.listCalls.last().second)
    }
}
