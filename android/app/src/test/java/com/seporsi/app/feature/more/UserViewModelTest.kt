package com.seporsi.app.feature.more

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.LoginDto
import com.seporsi.app.core.network.dto.UserDto
import com.seporsi.app.core.session.Session
import com.seporsi.app.feature.auth.AuthRepository
import com.seporsi.app.testutil.FakeSessionManager
import com.seporsi.app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeUserRepository(
    val users: MutableList<UserDto>,
) : UserRepository {
    override suspend fun list(): ApiResult<List<UserDto>> = ApiResult.Success(users.toList(), "Daftar pengguna")

    override suspend fun updateRole(id: Long, role: String): ApiResult<UserDto> {
        val idx = users.indexOfFirst { it.id == id }
        val updated = users[idx].copy(role = role)
        users[idx] = updated
        return ApiResult.Success(updated, "Peran pengguna diperbarui")
    }

    override suspend fun delete(id: Long): ApiResult<Unit> {
        users.removeAll { it.id == id }
        return ApiResult.Success(Unit, "Pengguna berhasil dihapus")
    }
}

private class FakeLogoutAuthRepository(
    var logoutResult: ApiResult<Unit> = ApiResult.Failure(0, "Server tidak dapat dihubungi"),
) : AuthRepository {
    override suspend fun login(email: String, password: String): ApiResult<LoginDto> =
        ApiResult.Failure(401, "err")

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmation: String,
    ): ApiResult<UserDto> = ApiResult.Failure(422, "err")

    override suspend fun logout(): ApiResult<Unit> = logoutResult
}

@OptIn(ExperimentalCoroutinesApi::class)
class UserViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val owner = UserDto(1, "Ibu Siti", "pemilik@seporsi.test", "owner")
    private val emp1 = UserDto(2, "Andi Pratama", "andi@seporsi.test", "employee")
    private val emp2 = UserDto(3, "Rudi Hartono", "rudi@seporsi.test", "employee")

    @Test
    fun own_account_has_no_actions() = runTest {
        val session = FakeSessionManager(Session("t", owner))
        val vm = UserViewModel(
            FakeUserRepository(mutableListOf(owner, emp1)),
            FakeLogoutAuthRepository(),
            session,
        )
        vm.load()
        advanceUntilIdle()

        val rows = (vm.uiState.value.content as UiState.Success).data
        assertFalse(rows.first { it.user.id == owner.id }.canEdit)
        assertTrue(rows.first { it.user.id == emp1.id }.canEdit)
    }

    @Test
    fun change_role_updates_row() = runTest {
        val session = FakeSessionManager(Session("t", owner))
        val vm = UserViewModel(
            FakeUserRepository(mutableListOf(owner, emp1)),
            FakeLogoutAuthRepository(),
            session,
        )
        vm.load()
        advanceUntilIdle()

        vm.changeRole(2L, "owner")
        advanceUntilIdle()

        val rows = (vm.uiState.value.content as UiState.Success).data
        assertEquals("owner", rows.first { it.user.id == 2L }.user.role)
    }

    @Test
    fun delete_user_removes_row_after_confirm() = runTest {
        val session = FakeSessionManager(Session("t", owner))
        val vm = UserViewModel(
            FakeUserRepository(mutableListOf(owner, emp1, emp2)),
            FakeLogoutAuthRepository(),
            session,
        )
        vm.load()
        advanceUntilIdle()

        vm.deleteUser(3L)
        advanceUntilIdle()

        val rows = (vm.uiState.value.content as UiState.Success).data
        assertEquals(2, rows.size)
        assertTrue(rows.none { it.user.id == 3L })
    }

    @Test
    fun logout_clears_session_even_if_server_fails() = runTest {
        val session = FakeSessionManager(Session("t", owner))
        val vm = UserViewModel(
            FakeUserRepository(mutableListOf(owner)),
            FakeLogoutAuthRepository(ApiResult.Failure(0, "Server tidak dapat dihubungi")),
            session,
        )

        vm.logout()
        advanceUntilIdle()

        assertEquals(1, session.clearCount)
        assertNull(session.currentToken())
    }
}
