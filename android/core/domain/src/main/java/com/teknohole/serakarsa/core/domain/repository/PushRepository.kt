package com.teknohole.serakarsa.core.domain.repository

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.notification.AppNotification
import kotlinx.coroutines.flow.Flow

/** Hasil registrasi token ke backend: id device yang dibutuhkan untuk unregister. */
data class RegisteredDevice(val deviceId: String?)

interface PushRepository {
    suspend fun registerDevice(token: String): Resource<RegisteredDevice, Error>

    suspend fun unregisterDevice(deviceId: String): Resource<Unit, Error>

    suspend fun getUserDevices(): Resource<List<UserDevice>, Error>
}

/** Device milik user sesuai schema `DeviceUser` pada spec. */
data class UserDevice(
    val id: String,
    val name: String,
    val platform: String,
    val fcmToken: String,
    val updatedAt: String?
)

interface NotificationInboxRepository {
    fun observeNotifications(): Flow<List<AppNotification>>

    /** Mengambil daftar terbaru dari server lalu menggabungkannya ke cache lokal. */
    suspend fun refreshNotifications()

    /** Menyimpan notifikasi bila id belum ada. Mengembalikan true bila item baru. */
    suspend fun addNotification(notification: AppNotification): Boolean

    suspend fun markAsRead(id: String)
    suspend fun markAllAsRead()
    suspend fun deleteNotification(id: String)
    suspend fun deleteAll()
    suspend fun clear()

    suspend fun unreadCount(): Int
}