package com.teknohole.serakarsa.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import java.util.UUID
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

//ekstensi untuk menginisialisasi DataStore dengan nama file "auth_preferences"
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_preferences")

class AuthPreferencesImpl(private val context: Context) : AuthPreferences {
    private object PreferencesKeys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }

    override val sessionLock = Mutex()
    private val sessionId = stringPreferencesKey("session_id")
    private val pending = booleanPreferencesKey("push_cleanup_pending")
    private val expiredKey = booleanPreferencesKey("expired")
    private val closingKey = booleanPreferencesKey("closing")

    // Existing installations have tokens but no session ID until their next login.
    private fun Preferences.identity(): String? =
        if (this[PreferencesKeys.ACCESS_TOKEN].isNullOrBlank() &&
            this[PreferencesKeys.REFRESH_TOKEN].isNullOrBlank()
        ) null else this[sessionId] ?: "legacy"

    private fun Preferences.toSession() =
        AuthSession(identity(), this[pending] == true, this[expiredKey] == true, this[closingKey] == true)

    override val session = context.dataStore.data.map { it.toSession() }.distinctUntilChanged()

    override suspend fun credentials() = context.dataStore.data.first().let {
        SessionCredentials(it.toSession(), it[PreferencesKeys.ACCESS_TOKEN], it[PreferencesKeys.REFRESH_TOKEN])
    }

    override fun getAccessToken(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[PreferencesKeys.ACCESS_TOKEN]
        }
    }

    override fun getRefreshToken(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[PreferencesKeys.REFRESH_TOKEN]
        }
    }

    override suspend fun saveTokens(accessToken: String, refreshToken: String) = sessionLock.withLock {
        context.dataStore.edit {
            if (it.identity() != null) it[pending] = true
            it[sessionId] = UUID.randomUUID().toString()
            it[PreferencesKeys.ACCESS_TOKEN] = accessToken
            it[PreferencesKeys.REFRESH_TOKEN] = refreshToken
            it.remove(expiredKey)
            it.remove(closingKey)
        }
        Unit
    }

    override suspend fun replaceTokens(sessionId: String, expected: String, access: String, refresh: String): Boolean {
        var updated = false
        context.dataStore.edit {
            if (it.identity() == sessionId && it[PreferencesKeys.ACCESS_TOKEN] == expected && it[closingKey] != true) {
                it[PreferencesKeys.ACCESS_TOKEN] = access
                it[PreferencesKeys.REFRESH_TOKEN] = refresh
                updated = true
            }
        }
        return updated
    }

    override suspend fun beginLogout(sessionId: String) {
        context.dataStore.edit {
            if (it.identity() == sessionId) it[closingKey] = true
        }
    }

    override suspend fun endSession(sessionId: String, expired: Boolean, cleanupPending: Boolean) {
        context.dataStore.edit {
            if (it.identity() != sessionId) return@edit
            it.clear()
            it[expiredKey] = expired
            it[pending] = cleanupPending
        }
    }

    override suspend fun finishCleanup() {
        context.dataStore.edit { it.remove(pending) }
    }
}
