package com.seporsi.app.testutil

import com.seporsi.app.core.network.dto.UserDto
import com.seporsi.app.core.session.Session
import com.seporsi.app.core.session.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSessionManager(initial: Session? = null) : SessionManager {
    private val _session = MutableStateFlow(initial)
    override val session: Flow<Session?> = _session

    var saveCount = 0
        private set
    var clearCount = 0
        private set

    override suspend fun save(token: String, user: UserDto) {
        saveCount++
        _session.value = Session(token, user)
    }

    override suspend fun clear() {
        clearCount++
        _session.value = null
    }

    override suspend fun currentToken(): String? = _session.value?.token
}
