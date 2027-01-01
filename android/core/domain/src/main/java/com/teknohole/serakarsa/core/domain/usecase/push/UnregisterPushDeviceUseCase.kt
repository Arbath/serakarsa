package com.teknohole.serakarsa.core.domain.usecase.push

import com.teknohole.serakarsa.core.common.log.AppLog
import com.teknohole.serakarsa.core.datastore.NotificationInboxPreferences
import com.teknohole.serakarsa.core.datastore.PushPreferences
import com.teknohole.serakarsa.core.domain.gateway.PushMessagingGateway
import com.teknohole.serakarsa.core.domain.repository.PushRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/**
 * Membersihkan perangkat dari push milik user sebelumnya. Dipanggil dari
 * [com.teknohole.serakarsa.core.domain.usecase.session.LogoutUseCase] **sebelum** token sesi
 * dihapus karena endpoint unregister butuh auth.
 *
 * Seluruh langkah best-effort dan dibatasi timeout: kegagalan (backend belum ada,
 * offline, FCM tidak tersedia) tidak pernah diteruskan ke pemanggil.
 */
class UnregisterPushDeviceUseCase @Inject constructor(
    private val gateway: PushMessagingGateway,
    private val pushRepository: PushRepository,
    private val pushPreferences: PushPreferences,
    private val inboxPreferences: NotificationInboxPreferences
) {
    suspend operator fun invoke() {
        val storedToken = pushPreferences.getToken()
        val storedDeviceId = pushPreferences.getRegisteredDeviceId()

        // 1. Unregister token di backend selama token sesi masih valid.
        if (storedDeviceId != null) {
            runStep("unregisterDevice") { pushRepository.unregisterDevice(storedDeviceId) }
        }

        // 2. Unsubscribe dari topic yang tercatat lokal (tetap jalan saat offline).
        val topics = pushPreferences.getSubscribedTopics().toList()
        for (topic in topics) {
            val success = runStep("unsubscribe") { gateway.unsubscribeFromTopic(topic) }
            if (success == true) {
                pushPreferences.saveSubscribedTopics(
                    pushPreferences.getSubscribedTopics() - topic
                )
            }
        }

        // 3. Hapus token lokal agar perangkat tidak lagi menerima push user lama.
        runStep("deleteToken") { gateway.deleteToken() }
        runStep("clearPushState") {
            pushPreferences.saveToken(null)
            pushPreferences.saveRegisteredToken(null)
            pushPreferences.saveRegisteredDeviceId(null)
            pushPreferences.saveRegisteredUserId(null)
            pushPreferences.saveSubscribedTopics(emptySet())
            pushPreferences.setPending(false)
            Unit
        }

        // 4. Bersihkan inbox agar notifikasi user lama tidak terbaca user berikutnya.
        runStep("clearInbox") {
            inboxPreferences.clear()
            Unit
        }

        if (storedToken == null) {
            AppLog.d(TAG, "Tidak ada token push tersimpan; cleanup tetap dijalankan")
        }
    }

    private suspend fun <T> runStep(name: String, block: suspend () -> T): T? =
        try {
            withTimeoutOrNull(STEP_TIMEOUT_MS) { block() }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            AppLog.w(TAG, "Langkah unregister push '$name' gagal: ${throwable::class.simpleName}")
            null
        }

    private companion object {
        const val TAG = "PushCleanup"
        const val STEP_TIMEOUT_MS = 5_000L
    }
}