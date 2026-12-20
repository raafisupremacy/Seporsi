package com.seporsi.app.feature.auth

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.dto.LoginDto
import com.seporsi.app.core.network.dto.UserDto
import com.seporsi.app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private class StubRegisterAuthRepository(
    var registerResult: ApiResult<UserDto>,
) : AuthRepository {
    override suspend fun login(email: String, password: String): ApiResult<LoginDto> =
        ApiResult.Failure(401, "Email atau password salah")

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmation: String,
    ): ApiResult<UserDto> = registerResult

    override suspend fun logout(): ApiResult<Unit> = ApiResult.Success(Unit, "Berhasil keluar")
}

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun register_maps_field_errors() = runTest {
        val repo = StubRegisterAuthRepository(
            ApiResult.Failure(
                code = 422,
                message = "Data yang dikirim belum valid",
                fieldErrors = mapOf("email" to listOf("Email sudah digunakan")),
            )
        )
        val vm = RegisterViewModel(repo)

        vm.onNameChange("Andi Pratama")
        vm.onEmailChange("andi@seporsi.test")
        vm.onPasswordChange("rahasia123")
        vm.onConfirmationChange("rahasia123")
        vm.submit()
        advanceUntilIdle()

        assertEquals("Email sudah digunakan", vm.uiState.value.emailError)
    }

    @Test
    fun register_success_emits_navigate_to_login_with_message() = runTest {
        val repo = StubRegisterAuthRepository(
            ApiResult.Success(
                data = UserDto(2, "Andi Pratama", "andi@seporsi.test", "employee"),
                message = "Akun berhasil dibuat, silakan masuk",
            )
        )
        val vm = RegisterViewModel(repo)

        vm.onNameChange("Andi Pratama")
        vm.onEmailChange("andi@seporsi.test")
        vm.onPasswordChange("rahasia123")
        vm.onConfirmationChange("rahasia123")
        vm.submit()
        advanceUntilIdle()

        assertEquals("Akun berhasil dibuat, silakan masuk", vm.uiState.value.registeredMessage)
    }
}
