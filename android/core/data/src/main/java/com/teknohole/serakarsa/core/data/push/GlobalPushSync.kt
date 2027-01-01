package com.teknohole.serakarsa.core.data.push

import android.util.Log
import com.teknohole.serakarsa.core.common.di.ApplicationScope
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.core.datastore.PushPreferences
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.usecase.push.SyncPushRegistrationUseCase
import com.teknohole.serakarsa.core.domain.usecase.user.GetUserUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Titik masuk sinkronisasi push yang aman dipanggil dari UI mana pun:
 * dijalankan di application scope (tidak ditunggu UI) dan selalu best-effort.
 */
@Singleton
class GlobalPushSync @Inject constructor(
    @ApplicationScope private val applicationScope: CoroutineScope,
    private val syncPushRegistrationUseCase: SyncPushRegistrationUseCase,
    private val getUserUseCase: GetUserUseCase,
    private val authPreferences: AuthPreferences,
    private val pushPreferences: PushPreferences
) {
    /** Dipanggil setelah login/registrasi berhasil dan saat FCM mengeluarkan token baru. */
    fun syncInBackground() {
        applicationScope.launch { sync() }
    }

    /** Dipanggil saat aplikasi dibuka; hanya berjalan bila sesi tersimpan masih ada. */
    fun syncIfSessionActiveInBackground() {
        applicationScope.launch {
            val hasSession = authPreferences.getAccessToken().first().isNullOrBlank().not()
            if (hasSession) sync()
        }
    }

    /**
     * Dipanggil dari [com.google.firebase.messaging.FirebaseMessagingService.onNewToken].
     * Token selalu disimpan dulu agar bisa dipakai sinkronisasi setelah login.
     */
    fun onNewTokenInBackground(token: String) {
        applicationScope.launch {
            pushPreferences.saveToken(token)
            pushPreferences.setPending(true)
            val hasSession = authPreferences.getAccessToken().first().isNullOrBlank().not()
            if (hasSession) sync()
        }
    }

    suspend fun sync() {
        try {
            val userId = resolveUserId()
            syncPushRegistrationUseCase(userId)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            Log.w(TAG, "Sinkronisasi push gagal: ${throwable::class.simpleName}")
            runCatching { pushPreferences.setPending(true) }
        }
    }

    private suspend fun resolveUserId(): String? {
        val cached = getUserUseCase.userState.value
        if (cached is Resource.Success) return cached.data.id

        // Profil belum ada di memori (mis. baru buka aplikasi): ambil dari jaringan.
        getUserUseCase.refreshUser()
        val refreshed = getUserUseCase.userState.value
        return (refreshed as? Resource.Success)?.data?.id
    }

    private companion object {
        const val TAG = "PushSync"
    }
}