package com.seporsi.app.feature.auth

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.ApiService
import com.seporsi.app.core.network.dto.LoginDto
import com.seporsi.app.core.network.dto.LoginRequestDto
import com.seporsi.app.core.network.dto.RegisterRequestDto
import com.seporsi.app.core.network.dto.UserDto
import com.seporsi.app.core.network.safeApiCall
import com.seporsi.app.core.network.safeApiCallUnit

interface AuthRepository {
    suspend fun login(email: String, password: String): ApiResult<LoginDto>
    suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmation: String,
    ): ApiResult<UserDto>
    suspend fun logout(): ApiResult<Unit>
}

class NetworkAuthRepository(
    private val api: ApiService,
) : AuthRepository {

    override suspend fun login(email: String, password: String): ApiResult<LoginDto> {
        return safeApiCall { api.login(LoginRequestDto(email = email.trim(), password = password)) }
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmation: String,
    ): ApiResult<UserDto> {
        return safeApiCall {
            api.register(
                RegisterRequestDto(
                    name = name.trim(),
                    email = email.trim(),
                    password = password,
                    passwordConfirmation = confirmation,
                )
            )
        }
    }

    override suspend fun logout(): ApiResult<Unit> {
        return safeApiCallUnit { api.logout() }
    }
}
