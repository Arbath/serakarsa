package com.teknohole.serakarsa.core.data.repository

import android.util.Log
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.mapper.toDomain
import com.teknohole.serakarsa.core.data.mapper.toStored
import com.teknohole.serakarsa.core.data.source.remote.source.NotificationRemoteDataSource
import com.teknohole.serakarsa.core.datastore.NotificationInboxPreferences
import com.teknohole.serakarsa.core.domain.model.notification.AppNotification
import com.teknohole.serakarsa.core.domain.repository.NotificationInboxRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.withLock
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Inbox notifikasi bersifat dua arah: server adalah sumber daftar, penyimpanan
 * lokal adalah cache yang selalu bisa ditampilkan (termasuk saat backend/gagal).
 * Semua panggilan server best-effort — kegagalan tidak pernah mengganggu UI.
 */
@Singleton
class NotificationInboxRepositoryImpl @Inject constructor(
    private val auth: AuthPreferences,
    private val preferences: NotificationInboxPreferences,
    private val remoteDataSource: NotificationRemoteDataSource
) : NotificationInboxRepository {

    override fun observeNotifications(): Flow<List<AppNotification>> =
        combine(auth.session, preferences.observeNotifications()) { session, items ->
            if (session.acceptsPush) items.map { it.toDomain() } else emptyList()
        }

    override suspend fun refreshNotifications() {
        val session = auth.session.first()
        if (!session.acceptsPush) return
        val remote = runCatchingRemote("refresh") { remoteDataSource.getNotifications() } ?: return
        if (remote is Resource.Success && remote.data.success) {
            val serverItems = remote.data.data.orEmpty().mapNotNull { it.toDomain() }
            auth.sessionLock.withLock {
                if (auth.session.first() == session) {
                    preferences.mergeFromServer(serverItems.map { it.toStored() })
                }
            }
        }
    }

    override suspend fun addNotification(notification: AppNotification): Boolean =
        preferences.addNotification(notification.toStored())

    override suspend fun markAsRead(id: String) {
        preferences.markAsRead(id)
        runCatchingRemote("markAsRead") { remoteDataSource.markAsRead(id) }
    }

    override suspend fun markAllAsRead() {
        preferences.markAllAsRead()
        runCatchingRemote("markAllAsRead") { remoteDataSource.markAllAsRead() }
    }

    override suspend fun deleteNotification(id: String) {
        // Best-effort ke server, lokal selalu dihapus agar aksi user tidak gagal.
        runCatchingRemote("delete") { remoteDataSource.deleteNotification(id) }
        preferences.deleteNotification(id)
    }

    override suspend fun deleteAll() {
        val ids = preferences.getNotifications().map { it.id }
        ids.forEach { id ->
            runCatchingRemote("delete") { remoteDataSource.deleteNotification(id) }
        }
        preferences.deleteAll()
    }

    override suspend fun clear() = preferences.clear()

    override suspend fun unreadCount(): Int =
        preferences.getNotifications().count { !it.isRead }

    private suspend fun <T> runCatchingRemote(name: String, block: suspend () -> T): T? =
        try {
            block()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            Log.w(TAG, "Sinkronisasi notifikasi '$name' gagal: ${throwable::class.simpleName}")
            null
        }

    private companion object {
        const val TAG = "NotificationSync"
    }
}