package com.teknohole.serakarsa.core.datastore

import com.teknohole.serakarsa.core.datastore.model.StoredNotification
import kotlinx.coroutines.flow.Flow

interface NotificationInboxPreferences {
    fun observeNotifications(): Flow<List<StoredNotification>>

    suspend fun getNotifications(): List<StoredNotification>

    /** Mengembalikan true bila item baru (belum ada di inbox). */
    suspend fun addNotification(notification: StoredNotification): Boolean

    /**
     * Menggabungkan daftar dari server dengan cache lokal: item server menang untuk
     * id yang sama, item lokal yang belum ada di server tetap dipertahankan.
     */
    suspend fun mergeFromServer(notifications: List<StoredNotification>)

    suspend fun markAsRead(id: String)
    suspend fun markAllAsRead()

    /** Mengembalikan true bila ada item yang terhapus. */
    suspend fun deleteNotification(id: String): Boolean
    suspend fun deleteAll()

    suspend fun clear()
}