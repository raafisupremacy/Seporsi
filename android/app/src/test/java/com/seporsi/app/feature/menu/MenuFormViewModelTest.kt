package com.seporsi.app.feature.menu

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.dto.CategoryDto
import com.seporsi.app.core.network.dto.ProductDto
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
import java.io.File

private class FakeFormMenuRepo(
    var existing: ProductDto? = null,
    var deleteResult: ApiResult<Unit> = ApiResult.Success(Unit, "Menu berhasil dihapus"),
) : MenuRepository {
    var savedId: Long? = -1L
    var savedForm: MenuForm? = null

    override suspend fun list(search: String?, categoryId: Long?, availableOnly: Boolean): ApiResult<List<ProductDto>> =
        ApiResult.Success(emptyList(), "ok")

    override suspend fun get(id: Long): ApiResult<ProductDto> {
        val p = existing
        return if (p != null) ApiResult.Success(p, "ok") else ApiResult.Failure(404, "Data tidak ditemukan")
    }

    override suspend fun setAvailability(id: Long, available: Boolean): ApiResult<ProductDto> = ApiResult.Failure(500, "err")

    override suspend fun save(id: Long?, form: MenuForm, image: File?): ApiResult<ProductDto> {
        savedId = id
        savedForm = form
        return ApiResult.Success(
            ProductDto(
                id = id ?: 10L,
                categoryId = form.categoryId ?: 1L,
                name = form.name,
                price = form.price.toLongOrNull() ?: 0L,
                description = form.description.takeIf { it.isNotBlank() },
                isAvailable = form.isAvailable,
            ),
            "Menu berhasil disimpan",
        )
    }

    override suspend fun delete(id: Long): ApiResult<Unit> = deleteResult
}

private class FakeMenuFormCategoryRepo : CategoryRepository {
    override suspend fun list(): ApiResult<List<CategoryDto>> = ApiResult.Success(
        listOf(CategoryDto(1, "Makanan utama", 5), CategoryDto(3, "Minuman", 2)),
        "ok",
    )

    override suspend fun create(name: String): ApiResult<CategoryDto> = ApiResult.Failure(500, "err")
    override suspend fun update(id: Long, name: String): ApiResult<CategoryDto> = ApiResult.Failure(500, "err")
    override suspend fun delete(id: Long): ApiResult<Unit> = ApiResult.Success(Unit, "ok")
}

@OptIn(ExperimentalCoroutinesApi::class)
class MenuFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun validation_messages_match_contract() = runTest {
        val repo = FakeFormMenuRepo()
        val vm = MenuFormViewModel(null, repo, FakeMenuFormCategoryRepo(), FakeSessionManager())
        vm.load()
        advanceUntilIdle()

        vm.onNameChange("")
        vm.onPriceChange("0")
        vm.save()
        advanceUntilIdle()

        assertEquals("Nama menu wajib diisi", vm.uiState.value.nameError)
        assertEquals("Harga harus lebih dari 0", vm.uiState.value.priceError)
        assertEquals("Pilih kategori dulu", vm.uiState.value.categoryError)
    }

    @Test
    fun price_accepts_dotted_input() = runTest {
        val repo = FakeFormMenuRepo()
        val vm = MenuFormViewModel(null, repo, FakeMenuFormCategoryRepo(), FakeSessionManager())
        vm.load()
        advanceUntilIdle()

        vm.onNameChange("Nasi pecel lele")
        vm.onPriceChange("14.000")
        vm.onCategorySelect(1L)
        vm.save()
        advanceUntilIdle()

        assertEquals("14000", repo.savedForm?.price)
        assertTrue(vm.uiState.value.finished)
    }

    @Test
    fun price_keeps_digits_only() = runTest {
        val vm = MenuFormViewModel(null, FakeFormMenuRepo(), FakeMenuFormCategoryRepo(), FakeSessionManager())

        vm.onPriceChange("14.0a00")

        assertEquals("14000", vm.uiState.value.price)
    }

    @Test
    fun edit_mode_prefills_and_calls_save_with_id() = runTest {
        val existing = ProductDto(
            id = 1L,
            categoryId = 1L,
            name = "Nasi ayam goreng",
            price = 15000L,
            description = "Nasi putih dengan ayam goreng",
            isAvailable = true,
        )
        val repo = FakeFormMenuRepo(existing = existing)
        val vm = MenuFormViewModel(1L, repo, FakeMenuFormCategoryRepo(), FakeSessionManager())
        vm.load()
        advanceUntilIdle()

        assertEquals("Nasi ayam goreng", vm.uiState.value.name)
        assertEquals("15000", vm.uiState.value.price)
        assertEquals(1L, vm.uiState.value.categoryId)

        vm.save()
        advanceUntilIdle()

        assertEquals(1L, repo.savedId)
        assertTrue(vm.uiState.value.finished)
    }

    @Test
    fun delete_conflict_suggests_mark_unavailable() = runTest {
        val existing = ProductDto(1L, 1L, null, "Nasi ayam goreng", 15000L)
        val repo = FakeFormMenuRepo(
            existing = existing,
            deleteResult = ApiResult.Failure(409, "Menu sudah pernah dipesan, tandai habis saja"),
        )
        val vm = MenuFormViewModel(1L, repo, FakeMenuFormCategoryRepo(), FakeSessionManager())
        vm.load()
        advanceUntilIdle()

        vm.delete()
        advanceUntilIdle()

        assertEquals("Menu sudah pernah dipesan, tandai habis saja", vm.uiState.value.errorMessage)
        assertFalse(vm.uiState.value.finished)
    }

    @Test
    fun load_again_after_rotation_keeps_edited_form() = runTest {
        val existing = ProductDto(1L, 1L, null, "Nasi ayam goreng", 15000L)
        val vm = MenuFormViewModel(
            1L,
            FakeFormMenuRepo(existing = existing),
            FakeMenuFormCategoryRepo(),
            FakeSessionManager(),
        )
        vm.load()
        advanceUntilIdle()
        vm.onNameChange("Nasi ayam bakar")

        vm.load()
        advanceUntilIdle()

        assertEquals("Nasi ayam bakar", vm.uiState.value.name)
    }
}
