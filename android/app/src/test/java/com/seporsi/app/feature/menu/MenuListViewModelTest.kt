package com.seporsi.app.feature.menu

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.CategoryDto
import com.seporsi.app.core.network.dto.ProductDto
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File

private class FakeListMenuRepository(
    var products: List<ProductDto>,
    var toggleGate: CompletableDeferred<ApiResult<ProductDto>>? = null,
) : MenuRepository {
    val listCategoryIds = mutableListOf<Long?>()

    override suspend fun list(search: String?, categoryId: Long?, availableOnly: Boolean): ApiResult<List<ProductDto>> {
        listCategoryIds.add(categoryId)
        val filtered = if (categoryId == null) products else products.filter { it.categoryId == categoryId }
        return ApiResult.Success(filtered, "Daftar menu")
    }

    override suspend fun get(id: Long): ApiResult<ProductDto> = ApiResult.Failure(404, "not found")

    override suspend fun setAvailability(id: Long, available: Boolean): ApiResult<ProductDto> {
        val gate = toggleGate
        if (gate != null) return gate.await()
        val updated = products.first { it.id == id }.copy(isAvailable = available)
        return ApiResult.Success(updated, "Ketersediaan menu diperbarui")
    }

    override suspend fun save(id: Long?, form: MenuForm, image: File?): ApiResult<ProductDto> = ApiResult.Failure(500, "err")
    override suspend fun delete(id: Long): ApiResult<Unit> = ApiResult.Success(Unit, "ok")
}

private class FakeListCategoryRepository : CategoryRepository {
    override suspend fun list(): ApiResult<List<CategoryDto>> = ApiResult.Success(
        listOf(CategoryDto(1, "Makanan utama", 1), CategoryDto(3, "Minuman", 1)),
        "Daftar kategori",
    )

    override suspend fun create(name: String): ApiResult<CategoryDto> = ApiResult.Failure(500, "err")
    override suspend fun update(id: Long, name: String): ApiResult<CategoryDto> = ApiResult.Failure(500, "err")
    override suspend fun delete(id: Long): ApiResult<Unit> = ApiResult.Success(Unit, "ok")
}

@OptIn(ExperimentalCoroutinesApi::class)
class MenuListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val nasiAyam = ProductDto(1, 1, null, "Nasi ayam goreng", 15000, isAvailable = true)
    private val esTeh = ProductDto(6, 3, null, "Es teh manis", 4000, isAvailable = true)

    @Test
    fun toggle_availability_is_optimistic_and_reverts_on_failure() = runTest {
        val gate = CompletableDeferred<ApiResult<ProductDto>>()
        val repo = FakeListMenuRepository(listOf(nasiAyam), toggleGate = gate)
        val ownerSession = FakeSessionManager(Session("t", UserDto(1, "Ibu Siti", "pemilik@seporsi.test", "owner")))
        val vm = MenuListViewModel(repo, FakeListCategoryRepository(), ownerSession)

        vm.load()
        advanceUntilIdle()

        vm.toggleAvailability(nasiAyam)
        val optimistic = (vm.uiState.value.content as UiState.Success).data.first()
        assertFalse(optimistic.isAvailable)

        gate.complete(ApiResult.Failure(0, "Server tidak dapat dihubungi"))
        advanceUntilIdle()

        val reverted = (vm.uiState.value.content as UiState.Success).data.first()
        assertTrue(reverted.isAvailable)
        assertEquals("Server tidak dapat dihubungi", vm.uiState.value.snackbarMessage)
    }

    @Test
    fun category_chip_filters() = runTest {
        val repo = FakeListMenuRepository(listOf(nasiAyam, esTeh))
        val ownerSession = FakeSessionManager(Session("t", UserDto(1, "Ibu Siti", "pemilik@seporsi.test", "owner")))
        val vm = MenuListViewModel(repo, FakeListCategoryRepository(), ownerSession)

        vm.load()
        advanceUntilIdle()

        vm.selectCategory(3L)
        advanceUntilIdle()

        assertEquals(3L, repo.listCategoryIds.last())
    }

    @Test
    fun employee_hides_owner_actions() = runTest {
        val repo = FakeListMenuRepository(listOf(nasiAyam))
        val empSession = FakeSessionManager(Session("t", UserDto(2, "Andi", "andi@seporsi.test", "employee")))
        val vm = MenuListViewModel(repo, FakeListCategoryRepository(), empSession)

        vm.load()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.canManage)
    }
}
