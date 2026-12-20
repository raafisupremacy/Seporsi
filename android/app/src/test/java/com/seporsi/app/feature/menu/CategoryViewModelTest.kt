package com.seporsi.app.feature.menu

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.dto.CategoryDto
import com.seporsi.app.testutil.FakeSessionManager
import com.seporsi.app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private class ConflictCategoryRepository : CategoryRepository {
    val items = mutableListOf(
        CategoryDto(1, "Makanan utama", 5),
        CategoryDto(3, "Minuman", 2),
    )

    override suspend fun list(): ApiResult<List<CategoryDto>> = ApiResult.Success(items.toList(), "ok")
    override suspend fun create(name: String): ApiResult<CategoryDto> {
        val created = CategoryDto(9, name, 0)
        items.add(created)
        return ApiResult.Success(created, "Kategori berhasil disimpan")
    }

    override suspend fun update(id: Long, name: String): ApiResult<CategoryDto> =
        ApiResult.Success(CategoryDto(id, name, 0), "Kategori berhasil disimpan")

    override suspend fun delete(id: Long): ApiResult<Unit> =
        ApiResult.Failure(409, "Kategori masih dipakai menu, pindahkan atau hapus menunya dulu")
}

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun delete_category_conflict_shows_message() = runTest {
        val repo = ConflictCategoryRepository()
        val vm = CategoryViewModel(repo, FakeSessionManager())

        vm.load()
        advanceUntilIdle()

        vm.delete(CategoryDto(3, "Minuman", 2))
        advanceUntilIdle()

        assertEquals(
            "Kategori masih dipakai menu, pindahkan atau hapus menunya dulu",
            vm.uiState.value.error,
        )
        assertEquals(2, vm.uiState.value.categories.size)
    }
}
