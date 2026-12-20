package com.seporsi.app.feature.menu

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.ApiService
import com.seporsi.app.core.network.dto.CategoryDto
import com.seporsi.app.core.network.dto.CategoryRequestDto
import com.seporsi.app.core.network.safeApiCall
import com.seporsi.app.core.network.safeApiCallUnit

interface CategoryRepository {
    suspend fun list(): ApiResult<List<CategoryDto>>
    suspend fun create(name: String): ApiResult<CategoryDto>
    suspend fun update(id: Long, name: String): ApiResult<CategoryDto>
    suspend fun delete(id: Long): ApiResult<Unit>
}

class NetworkCategoryRepository(
    private val api: ApiService,
) : CategoryRepository {

    override suspend fun list(): ApiResult<List<CategoryDto>> {
        return safeApiCall { api.getCategories() }
    }

    override suspend fun create(name: String): ApiResult<CategoryDto> {
        return safeApiCall { api.createCategory(CategoryRequestDto(name.trim())) }
    }

    override suspend fun update(id: Long, name: String): ApiResult<CategoryDto> {
        return safeApiCall { api.updateCategory(id, CategoryRequestDto(name.trim())) }
    }

    override suspend fun delete(id: Long): ApiResult<Unit> {
        return safeApiCallUnit { api.deleteCategory(id) }
    }
}
