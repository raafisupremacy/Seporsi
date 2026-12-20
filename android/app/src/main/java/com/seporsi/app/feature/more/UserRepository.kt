package com.seporsi.app.feature.more

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.ApiService
import com.seporsi.app.core.network.dto.UpdateUserRoleRequestDto
import com.seporsi.app.core.network.dto.UserDto
import com.seporsi.app.core.network.safeApiCall
import com.seporsi.app.core.network.safeApiCallUnit

interface UserRepository {
    suspend fun list(): ApiResult<List<UserDto>>
    suspend fun updateRole(id: Long, role: String): ApiResult<UserDto>
    suspend fun delete(id: Long): ApiResult<Unit>
}

class NetworkUserRepository(
    private val api: ApiService,
) : UserRepository {

    override suspend fun list(): ApiResult<List<UserDto>> {
        return safeApiCall { api.getUsers() }
    }

    override suspend fun updateRole(id: Long, role: String): ApiResult<UserDto> {
        return safeApiCall { api.updateUserRole(id, UpdateUserRoleRequestDto(role)) }
    }

    override suspend fun delete(id: Long): ApiResult<Unit> {
        return safeApiCallUnit { api.deleteUser(id) }
    }
}
