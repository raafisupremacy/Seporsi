package com.seporsi.app.core.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.seporsi.app.core.network.dto.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "seporsi_session")

data class Session(
    val token: String,
    val user: UserDto,
)

interface SessionManager {
    val session: Flow<Session?>
    suspend fun save(token: String, user: UserDto)
    suspend fun clear()
    suspend fun currentToken(): String?
}

class SessionStore(private val context: Context) : SessionManager {

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USER_ID = longPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_ROLE = stringPreferencesKey("user_role")
    }

    override val session: Flow<Session?> = context.sessionDataStore.data.map { prefs ->
        val token = prefs[Keys.TOKEN]
        val id = prefs[Keys.USER_ID]
        val name = prefs[Keys.USER_NAME]
        val email = prefs[Keys.USER_EMAIL]
        val role = prefs[Keys.USER_ROLE]

        if (token.isNullOrBlank() || id == null || name == null || email == null || role == null) {
            null
        } else {
            Session(
                token = token,
                user = UserDto(
                    id = id,
                    name = name,
                    email = email,
                    role = role,
                ),
            )
        }
    }

    override suspend fun save(token: String, user: UserDto) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.USER_ID] = user.id
            prefs[Keys.USER_NAME] = user.name
            prefs[Keys.USER_EMAIL] = user.email
            prefs[Keys.USER_ROLE] = user.role
        }
    }

    override suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }

    override suspend fun currentToken(): String? {
        return context.sessionDataStore.data.first()[Keys.TOKEN]
    }
}
