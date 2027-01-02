package com.teknohole.serakarsa.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.teknohole.serakarsa.core.datastore.model.StoredNotification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.inboxDataStore: DataStore<Preferences> by preferencesDataStore(name = "notification_inbox")

/**
 * Inbox notifikasi lokal. Disimpan sebagai satu string JSON karena volumenya kecil
 * (maksimal [maxItems] item) dan tidak butuh query.
 */
class NotificationInboxPreferencesImpl(
    private val context: Context,
    private val gson: Gson = Gson(),
    private val maxItems: Int = MAX_ITEMS
) : NotificationInboxPreferences {

    private object PreferencesKeys {
        val INBOX = stringPreferencesKey("notification_inbox")
    }

    private val listType = object : TypeToken<List<StoredNotification>>() {}.type

    override fun observeNotifications(): Flow<List<StoredNotification>> =
        context.inboxDataStore.data
            .catch { throwable -> if (throwable is IOException) emit(emptyPreferences()) else throw throwable }
            .map { preferences -> decode(preferences[PreferencesKeys.INBOX]) }

    override suspend fun getNotifications(): List<StoredNotification> {
        var result: List<StoredNotification> = emptyList()
        context.inboxDataStore.edit { preferences ->
            result = decode(preferences[PreferencesKeys.INBOX])
        }
        return result
    }

    override suspend fun addNotification(notification: StoredNotification): Boolean {
        var isNew = false
        context.inboxDataStore.edit { preferences ->
            val current = decode(preferences[PreferencesKeys.INBOX])
            if (current.any { it.id == notification.id }) {
                isNew = false
                return@edit
            }
            isNew = true
            val updated = (current + notification)
                .sortedByDescending { it.receivedAt }
                .take(maxItems)
            preferences[PreferencesKeys.INBOX] = encode(updated)
        }
        return isNew
    }

    override suspend fun mergeFromServer(notifications: List<StoredNotification>) {
        context.inboxDataStore.edit { preferences ->
            val serverById = notifications.associateBy { it.id }
            val localOnly = decode(preferences[PreferencesKeys.INBOX])
                .filterNot { serverById.containsKey(it.id) }
            val merged = (localOnly + serverById.values)
                .sortedByDescending { it.receivedAt }
                .take(maxItems)
            preferences[PreferencesKeys.INBOX] = encode(merged)
        }
    }

    override suspend fun markAsRead(id: String) {
        context.inboxDataStore.edit { preferences ->
            val current = decode(preferences[PreferencesKeys.INBOX])
            val updated = current.map { item ->
                if (item.id == id) item.copy(isRead = true) else item
            }
            preferences[PreferencesKeys.INBOX] = encode(updated)
        }
    }

    override suspend fun markAllAsRead() {
        context.inboxDataStore.edit { preferences ->
            val current = decode(preferences[PreferencesKeys.INBOX])
            preferences[PreferencesKeys.INBOX] = encode(current.map { it.copy(isRead = true) })
        }
    }

    override suspend fun deleteNotification(id: String): Boolean {
        var removed = false
        context.inboxDataStore.edit { preferences ->
            val current = decode(preferences[PreferencesKeys.INBOX])
            val updated = current.filterNot { it.id == id }
            removed = updated.size != current.size
            preferences[PreferencesKeys.INBOX] = encode(updated)
        }
        return removed
    }

    override suspend fun deleteAll() {
        context.inboxDataStore.edit { preferences ->
            preferences[PreferencesKeys.INBOX] = encode(emptyList())
        }
    }

    override suspend fun clear() {
        context.inboxDataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.INBOX)
        }
    }

    private fun decode(raw: String?): List<StoredNotification> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            gson.fromJson<List<StoredNotification>>(raw, listType) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encode(items: List<StoredNotification>): String = gson.toJson(items, listType)

    companion object {
        const val MAX_ITEMS = 100
    }
}