package com.seporsi.app.feature.auth

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.dto.LoginDto
import com.seporsi.app.core.network.dto.UserDto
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

private class FakeAuthRepository(
    var loginResult: ApiResult<LoginDto> = ApiResult.Success(
        data = LoginDto("t", UserDto(1, "Ibu Siti", "pemilik@seporsi.test", "owner")),
        message = "Berhasil masuk",
    ),
    var registerResult: ApiResult<UserDto> = ApiResult.Success(
        data = UserDto(2, "Andi Pratama", "andi@seporsi.test", "employee"),
        message = "Akun berhasil dibuat, silakan masuk",
    ),
) : AuthRepository {
    var loginCalls = 0
    var registerCalls = 0

    override suspend fun login(email: String, password: String): ApiResult<LoginDto> {
        loginCalls++
        return loginResult
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmation: String,
    ): ApiResult<UserDto> {
        registerCalls++
        return registerResult
    }

    override suspend fun logout(): ApiResult<Unit> = ApiResult.Success(Unit, "Berhasil keluar")
}

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun login_success_saves_session() = runTest {
        val repo = FakeAuthRepository()
        val session = FakeSessionManager()
        val vm = LoginViewModel(repo, session)

        vm.onEmailChange("pemilik@seporsi.test")
        vm.onPasswordChange("password")
        vm.submit()
        advanceUntilIdle()

        assertEquals(1, session.saveCount)
        assertEquals("t", session.currentToken())
        assertTrue(vm.uiState.value.loggedIn)
    }

    @Test
    fun login_failure_shows_server_message() = runTest {
        val repo = FakeAuthRepository(
            loginResult = ApiResult.Failure(401, "Email atau password salah")
        )
        val session = FakeSessionManager()
        val vm = LoginViewModel(repo, session)

        vm.onEmailChange("pemilik@seporsi.test")
        vm.onPasswordChange("salah123")
        vm.submit()
        advanceUntilIdle()

        assertEquals("Email atau password salah", vm.uiState.value.errorMessage)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun login_validates_before_calling_server() = runTest {
        val repo = FakeAuthRepository()
        val session = FakeSessionManager()
        val vm = LoginViewModel(repo, session)

        vm.onEmailChange("")
        vm.onPasswordChange("password")
        vm.submit()
        advanceUntilIdle()

        assertEquals("Email wajib diisi", vm.uiState.value.emailError)
        assertEquals(0, repo.loginCalls)
    }

    @Test
    fun reset_form_after_register_clears_old_error() = runTest {
        val repo = FakeAuthRepository(
            loginResult = ApiResult.Failure(401, "Email atau password salah")
        )
        val vm = LoginViewModel(repo, FakeSessionManager())

        vm.onEmailChange("karyawan@seporsi.test")
        vm.onPasswordChange("salah123")
        vm.submit()
        advanceUntilIdle()

        vm.resetForm()

        assertEquals(LoginUiState(), vm.uiState.value)
    }
}
