package com.seporsi.app.feature.orders

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.dto.CategoryDto
import com.seporsi.app.core.network.dto.OrderCustomerDto
import com.seporsi.app.core.network.dto.OrderDto
import com.seporsi.app.core.network.dto.OrderItemDto
import com.seporsi.app.core.network.dto.ProductDto
import com.seporsi.app.feature.menu.CategoryRepository
import com.seporsi.app.feature.menu.MenuForm
import com.seporsi.app.feature.menu.MenuRepository
import com.seporsi.app.testutil.FakeSessionManager
import com.seporsi.app.testutil.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File

private class FakeFormMenuRepository(
    var products: List<ProductDto>,
) : MenuRepository {
    override suspend fun list(search: String?, categoryId: Long?, availableOnly: Boolean): ApiResult<List<ProductDto>> =
        ApiResult.Success(products, "Daftar menu")

    override suspend fun get(id: Long): ApiResult<ProductDto> = ApiResult.Failure(404, "not found")
    override suspend fun setAvailability(id: Long, available: Boolean): ApiResult<ProductDto> = ApiResult.Failure(500, "err")
    override suspend fun save(id: Long?, form: MenuForm, image: File?): ApiResult<ProductDto> = ApiResult.Failure(500, "err")
    override suspend fun delete(id: Long): ApiResult<Unit> = ApiResult.Success(Unit, "ok")
}

private class FakeFormCategoryRepository : CategoryRepository {
    override suspend fun list(): ApiResult<List<CategoryDto>> =
        ApiResult.Success(listOf(CategoryDto(1, "Makanan utama", 2), CategoryDto(3, "Minuman", 1)), "ok")

    override suspend fun create(name: String): ApiResult<CategoryDto> = ApiResult.Failure(500, "err")
    override suspend fun update(id: Long, name: String): ApiResult<CategoryDto> = ApiResult.Failure(500, "err")
    override suspend fun delete(id: Long): ApiResult<Unit> = ApiResult.Success(Unit, "ok")
}

private class FakeFormOrderRepository(
    var existingOrder: OrderDto? = null,
    var createGate: CompletableDeferred<ApiResult<OrderDto>>? = null,
    var createResult: ApiResult<OrderDto> = ApiResult.Success(
        OrderDto(id = 200, orderDate = "2026-12-19T12:40:00+07:00", status = "pending", total = 34000),
        "Pesanan berhasil dibuat",
    ),
    var updateResult: ApiResult<OrderDto> = ApiResult.Success(
        OrderDto(id = 128, orderDate = "2026-12-19T12:40:00+07:00", status = "pending", total = 34000),
        "Pesanan berhasil diubah",
    ),
) : OrderRepository {
    var createCalls = 0
    var updateCalls = 0

    override suspend fun list(status: String?, search: String?, date: String?): ApiResult<List<OrderDto>> =
        ApiResult.Success(emptyList(), "ok")

    override suspend fun get(id: Long): ApiResult<OrderDto> {
        val order = existingOrder
        return if (order != null) ApiResult.Success(order, "ok") else ApiResult.Failure(404, "Data tidak ditemukan")
    }

    override suspend fun create(body: OrderBody): ApiResult<OrderDto> {
        createCalls++
        val gate = createGate
        return gate?.await() ?: createResult
    }

    override suspend fun update(id: Long, body: OrderBody): ApiResult<OrderDto> {
        updateCalls++
        return updateResult
    }

    override suspend fun updateStatus(id: Long, status: String): ApiResult<OrderDto> = ApiResult.Failure(500, "err")
    override suspend fun delete(id: Long): ApiResult<Unit> = ApiResult.Success(Unit, "ok")
    override suspend fun pay(id: Long, method: String, amount: Long): ApiResult<OrderDto> = ApiResult.Failure(500, "err")
}

@OptIn(ExperimentalCoroutinesApi::class)
class OrderFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val nasiAyam = ProductDto(id = 1, categoryId = 1, name = "Nasi ayam goreng", price = 15000, isAvailable = true)
    private val nasiIkanHabis = ProductDto(id = 3, categoryId = 1, name = "Nasi ikan", price = 15000, isAvailable = false)
    private val esTeh = ProductDto(id = 6, categoryId = 3, name = "Es teh manis", price = 4000, isAvailable = true)

    @Test
    fun quantities_drive_total() = runTest {
        val vm = OrderFormViewModel(
            orderId = null,
            menuRepository = FakeFormMenuRepository(listOf(nasiAyam, nasiIkanHabis, esTeh)),
            categoryRepository = FakeFormCategoryRepository(),
            orderRepository = FakeFormOrderRepository(),
            sessionStore = FakeSessionManager(),
        )
        vm.load()
        advanceUntilIdle()

        vm.increment(nasiAyam)
        vm.increment(nasiAyam)
        vm.increment(esTeh)

        assertEquals("Rp34.000", vm.uiState.value.totalText)
        assertEquals(3, vm.uiState.value.totalQuantity)
    }

    @Test
    fun unavailable_menu_cannot_be_added() = runTest {
        val vm = OrderFormViewModel(
            orderId = null,
            menuRepository = FakeFormMenuRepository(listOf(nasiAyam, nasiIkanHabis)),
            categoryRepository = FakeFormCategoryRepository(),
            orderRepository = FakeFormOrderRepository(),
            sessionStore = FakeSessionManager(),
        )
        vm.load()
        advanceUntilIdle()

        vm.increment(nasiIkanHabis)

        assertEquals(0, vm.uiState.value.quantities[nasiIkanHabis.id] ?: 0)
    }

    @Test
    fun save_requires_at_least_one_item() = runTest {
        val orderRepo = FakeFormOrderRepository()
        val vm = OrderFormViewModel(
            orderId = null,
            menuRepository = FakeFormMenuRepository(listOf(nasiAyam)),
            categoryRepository = FakeFormCategoryRepository(),
            orderRepository = orderRepo,
            sessionStore = FakeSessionManager(),
        )
        vm.load()
        advanceUntilIdle()

        vm.save()
        advanceUntilIdle()

        assertEquals("Pilih minimal satu menu", vm.uiState.value.error)
        assertEquals(0, orderRepo.createCalls)
    }

    @Test
    fun save_sends_body_once_even_if_tapped_twice() = runTest {
        val gate = CompletableDeferred<ApiResult<OrderDto>>()
        val orderRepo = FakeFormOrderRepository(createGate = gate)
        val vm = OrderFormViewModel(
            orderId = null,
            menuRepository = FakeFormMenuRepository(listOf(nasiAyam)),
            categoryRepository = FakeFormCategoryRepository(),
            orderRepository = orderRepo,
            sessionStore = FakeSessionManager(),
        )
        vm.load()
        advanceUntilIdle()

        vm.increment(nasiAyam)
        vm.save()
        vm.save()

        gate.complete(
            ApiResult.Success(
                OrderDto(id = 200, orderDate = "2026-12-19T12:40:00+07:00", status = "pending", total = 15000),
                "Pesanan berhasil dibuat",
            )
        )
        advanceUntilIdle()

        assertEquals(1, orderRepo.createCalls)
    }

    @Test
    fun server_422_keeps_selection_and_shows_message() = runTest {
        val orderRepo = FakeFormOrderRepository(
            createResult = ApiResult.Failure(
                code = 422,
                message = "Data yang dikirim belum valid",
                fieldErrors = mapOf("items" to listOf("Nasi ikan sedang habis")),
            )
        )
        val vm = OrderFormViewModel(
            orderId = null,
            menuRepository = FakeFormMenuRepository(listOf(nasiAyam)),
            categoryRepository = FakeFormCategoryRepository(),
            orderRepository = orderRepo,
            sessionStore = FakeSessionManager(),
        )
        vm.load()
        advanceUntilIdle()

        vm.increment(nasiAyam)
        vm.save()
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.quantities[nasiAyam.id])
        assertTrue(vm.uiState.value.error?.contains("Nasi ikan sedang habis") == true)
    }

    @Test
    fun edit_mode_loads_existing_items() = runTest {
        val orderRepo = FakeFormOrderRepository(
            existingOrder = OrderDto(
                id = 128,
                orderDate = "2026-12-19T12:40:00+07:00",
                status = "pending",
                total = 34000,
                notes = "Tidak pedas",
                customer = OrderCustomerDto(7, "Bu Rina", "08123"),
                items = listOf(
                    OrderItemDto(1, nasiAyam.id, nasiAyam.name, 2, 15000, 30000),
                    OrderItemDto(2, esTeh.id, esTeh.name, 1, 4000, 4000),
                ),
                totalQuantity = 3,
            )
        )
        val vm = OrderFormViewModel(
            orderId = 128,
            menuRepository = FakeFormMenuRepository(listOf(nasiAyam, esTeh)),
            categoryRepository = FakeFormCategoryRepository(),
            orderRepository = orderRepo,
            sessionStore = FakeSessionManager(),
        )
        vm.load()
        advanceUntilIdle()

        assertEquals("Bu Rina", vm.uiState.value.customerName)
        assertEquals("Tidak pedas", vm.uiState.value.notes)
        assertEquals(2, vm.uiState.value.quantities[nasiAyam.id])
        assertEquals(1, vm.uiState.value.quantities[esTeh.id])

        vm.save()
        advanceUntilIdle()

        assertEquals(0, orderRepo.createCalls)
        assertEquals(1, orderRepo.updateCalls)
    }

    @Test
    fun load_again_after_rotation_keeps_filled_form() = runTest {
        val vm = OrderFormViewModel(
            orderId = null,
            menuRepository = FakeFormMenuRepository(listOf(nasiAyam, esTeh)),
            categoryRepository = FakeFormCategoryRepository(),
            orderRepository = FakeFormOrderRepository(),
            sessionStore = FakeSessionManager(),
        )
        vm.load()
        advanceUntilIdle()
        vm.increment(nasiAyam)
        vm.onCustomerNameChange("Bu Rina")

        vm.load()
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.quantities[nasiAyam.id])
        assertEquals("Bu Rina", vm.uiState.value.customerName)
    }
}
