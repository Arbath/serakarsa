package com.teknohole.serakarsa.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.pushDataStore: DataStore<Preferences> by preferencesDataStore(name = "push_preferences")

class PushPreferencesImpl(private val context: Context) : PushPreferences {

    private object PreferencesKeys {
        val TOKEN = stringPreferencesKey("push_token")
        val REGISTERED_TOKEN = stringPreferencesKey("push_registered_token")
        val REGISTERED_DEVICE_ID = stringPreferencesKey("push_registered_device_id")
        val REGISTERED_USER_ID = stringPreferencesKey("push_registered_user_id")
        val SUBSCRIBED_TOPICS = stringSetPreferencesKey("push_subscribed_topics")
        val PENDING = booleanPreferencesKey("push_pending")
        val PERMISSION_REQUESTED = booleanPreferencesKey("push_permission_requested")
    }

    private suspend fun <T> read(block: (Preferences) -> T): T =
        context.pushDataStore.data.map(block).first()

    override suspend fun getToken(): String? = read { it[PreferencesKeys.TOKEN] }

    override suspend fun saveToken(token: String?) {
        context.pushDataStore.edit { preferences ->
            if (token == null) preferences.remove(PreferencesKeys.TOKEN)
            else preferences[PreferencesKeys.TOKEN] = token
        }
    }

    override suspend fun getRegisteredToken(): String? = read { it[PreferencesKeys.REGISTERED_TOKEN] }

    override suspend fun saveRegisteredToken(token: String?) {
        context.pushDataStore.edit { preferences ->
            if (token == null) preferences.remove(PreferencesKeys.REGISTERED_TOKEN)
            else preferences[PreferencesKeys.REGISTERED_TOKEN] = token
        }
    }

    override suspend fun getRegisteredDeviceId(): String? = read { it[PreferencesKeys.REGISTERED_DEVICE_ID] }

    override suspend fun saveRegisteredDeviceId(deviceId: String?) {
        context.pushDataStore.edit { preferences ->
            if (deviceId == null) preferences.remove(PreferencesKeys.REGISTERED_DEVICE_ID)
            else preferences[PreferencesKeys.REGISTERED_DEVICE_ID] = deviceId
        }
    }

    override suspend fun getRegisteredUserId(): String? = read { it[PreferencesKeys.REGISTERED_USER_ID] }

    override suspend fun saveRegisteredUserId(userId: String?) {
        context.pushDataStore.edit { preferences ->
            if (userId == null) preferences.remove(PreferencesKeys.REGISTERED_USER_ID)
            else preferences[PreferencesKeys.REGISTERED_USER_ID] = userId
        }
    }

    override suspend fun getSubscribedTopics(): Set<String> =
        read { it[PreferencesKeys.SUBSCRIBED_TOPICS] } ?: emptySet()

    override suspend fun saveSubscribedTopics(topics: Set<String>) {
        context.pushDataStore.edit { preferences ->
            preferences[PreferencesKeys.SUBSCRIBED_TOPICS] = topics
        }
    }

    override suspend fun isPending(): Boolean = read { it[PreferencesKeys.PENDING] } ?: false

    override suspend fun setPending(pending: Boolean) {
        context.pushDataStore.edit { preferences ->
            preferences[PreferencesKeys.PENDING] = pending
        }
    }

    override suspend fun isPermissionRequested(): Boolean =
        read { it[PreferencesKeys.PERMISSION_REQUESTED] } ?: false

    override suspend fun setPermissionRequested(requested: Boolean) {
        context.pushDataStore.edit { preferences ->
            preferences[PreferencesKeys.PERMISSION_REQUESTED] = requested
        }
    }

    override suspend fun clear() {
        context.pushDataStore.edit { preferences ->
            val keepPermissionFlag = preferences[PreferencesKeys.PERMISSION_REQUESTED]
            preferences.clear()
            // Izin sistem bersifat per-instalasi, bukan per-user: jangan tanya ulang setelah logout.
            if (keepPermissionFlag != null) {
                preferences[PreferencesKeys.PERMISSION_REQUESTED] = keepPermissionFlag
            }
        }
    }
}