package com.seporsi.app.feature.orders

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.OrderDto
import com.seporsi.app.core.network.dto.TransactionDto
import com.seporsi.app.core.network.dto.UserDto
import com.seporsi.app.core.session.Session
import com.seporsi.app.testutil.FakeSessionManager
import com.seporsi.app.testutil.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeDetailOrderRepository(
    var order: OrderDto,
    var payGate: CompletableDeferred<ApiResult<OrderDto>>? = null,
) : OrderRepository {
    var payCalls = 0
    var lastPayMethod: String? = null
    var lastPayAmount: Long? = null

    override suspend fun list(status: String?, search: String?, date: String?): ApiResult<List<OrderDto>> =
        ApiResult.Success(emptyList(), "ok")

    override suspend fun get(id: Long): ApiResult<OrderDto> = ApiResult.Success(order, "Detail pesanan")
    override suspend fun create(body: OrderBody): ApiResult<OrderDto> = ApiResult.Failure(500, "err")
    override suspend fun update(id: Long, body: OrderBody): ApiResult<OrderDto> = ApiResult.Failure(500, "err")

    override suspend fun updateStatus(id: Long, status: String): ApiResult<OrderDto> {
        order = order.copy(status = status)
        return ApiResult.Success(order, "Status pesanan diperbarui")
    }

    override suspend fun delete(id: Long): ApiResult<Unit> = ApiResult.Success(Unit, "Pesanan berhasil dihapus")

    override suspend fun pay(id: Long, method: String, amount: Long): ApiResult<OrderDto> {
        payCalls++
        lastPayMethod = method
        lastPayAmount = amount
        val gate = payGate
        if (gate != null) return gate.await()
        order = order.copy(
            status = "completed",
            transaction = TransactionDto(
                paymentMethod = method,
                amount = amount,
                change = (amount - order.total).coerceAtLeast(0),
                paymentStatus = "paid",
                paidAt = "2026-12-19T12:51:00+07:00",
            ),
        )
        return ApiResult.Success(order, "Pembayaran dicatat. Pesanan selesai.")
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class OrderDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun sampleOrder(status: String, total: Long = 30000) = OrderDto(
        id = 127,
        orderDate = "2026-12-19T12:32:00+07:00",
        status = status,
        total = total,
    )

    private val ownerSession = FakeSessionManager(
        Session("t", UserDto(1, "Ibu Siti", "pemilik@seporsi.test", "owner"))
    )
    private val employeeSession = FakeSessionManager(
        Session("t", UserDto(2, "Andi Pratama", "andi@seporsi.test", "employee"))
    )

    @Test
    fun primary_action_per_status() = runTest {
        val cases = listOf(
            "pending" to "Mulai proses",
            "processing" to "Tandai siap diambil",
            "ready" to "Catat pembayaran",
            "completed" to null,
            "cancelled" to null,
        )

        for ((status, expectedLabel) in cases) {
            val vm = OrderDetailViewModel(127, FakeDetailOrderRepository(sampleOrder(status)), employeeSession)
            vm.load()
            advanceUntilIdle()
            assertEquals("Status $status", expectedLabel, vm.primaryAction.value?.label)
        }
    }

    @Test
    fun cancel_allowed_only_pending_or_processing() = runTest {
        val allowed = mapOf(
            "pending" to true,
            "processing" to true,
            "ready" to false,
            "completed" to false,
            "cancelled" to false,
        )

        for ((status, expected) in allowed) {
            val vm = OrderDetailViewModel(127, FakeDetailOrderRepository(sampleOrder(status)), employeeSession)
            vm.load()
            advanceUntilIdle()
            assertEquals("Status $status", expected, vm.uiState.value.canCancel)
        }
    }

    @Test
    fun employee_cannot_see_delete() = runTest {
        val vmEmployee = OrderDetailViewModel(127, FakeDetailOrderRepository(sampleOrder("pending")), employeeSession)
        vmEmployee.load()
        advanceUntilIdle()
        assertFalse(vmEmployee.uiState.value.canDelete)

        val vmOwner = OrderDetailViewModel(127, FakeDetailOrderRepository(sampleOrder("pending")), ownerSession)
        vmOwner.load()
        advanceUntilIdle()
        assertTrue(vmOwner.uiState.value.canDelete)
    }

    @Test
    fun pay_success_shows_snackbar_and_completed() = runTest {
        val repo = FakeDetailOrderRepository(sampleOrder("ready", total = 30000))
        val vm = OrderDetailViewModel(127, repo, employeeSession)
        vm.load()
        advanceUntilIdle()

        vm.pay("cash", 50000)
        advanceUntilIdle()

        val order = (vm.uiState.value.content as UiState.Success).data
        assertEquals("completed", order.status)
        assertEquals("Pembayaran dicatat. Pesanan selesai.", vm.uiState.value.snackbarMessage)
        assertNull(vm.primaryAction.value)
    }

    @Test
    fun pay_twice_sends_one_request() = runTest {
        val gate = CompletableDeferred<ApiResult<OrderDto>>()
        val repo = FakeDetailOrderRepository(sampleOrder("ready", total = 30000), payGate = gate)
        val vm = OrderDetailViewModel(127, repo, employeeSession)
        vm.load()
        advanceUntilIdle()

        vm.pay("cash", 50000)
        vm.pay("cash", 50000)

        gate.complete(ApiResult.Success(sampleOrder("completed", 30000), "Pembayaran dicatat. Pesanan selesai."))
        advanceUntilIdle()

        assertEquals(1, repo.payCalls)
    }

    @Test
    fun transfer_and_qris_use_total_as_amount() = runTest {
        val repo = FakeDetailOrderRepository(sampleOrder("ready", total = 30000))
        val vm = OrderDetailViewModel(127, repo, employeeSession)
        vm.load()
        advanceUntilIdle()

        vm.pay("qris", 999999)
        advanceUntilIdle()

        assertEquals("qris", repo.lastPayMethod)
        assertEquals(30000L, repo.lastPayAmount)
    }
}
