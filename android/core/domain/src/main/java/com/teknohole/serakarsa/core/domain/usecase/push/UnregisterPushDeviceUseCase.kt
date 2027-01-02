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
    suspend operator fun invoke(unregisterRemote: Boolean = true): Boolean {
        // Stop local delivery first, even if the server is unreachable.
        val disabled = runStep("autoInit") { gateway.setAutoInit(false) } != null
        val dismissed = runStep("notifications") { gateway.clearNotifications() } != null
        val cleared = runStep("clearInbox") { inboxPreferences.clear() } != null
        val deviceId = pushPreferences.getRegisteredDeviceId()
        if (unregisterRemote && !deviceId.isNullOrBlank()) {
            runStep("unregisterDevice") { pushRepository.unregisterDevice(deviceId) }
        }

        val topics = pushPreferences.getSubscribedTopics()
        val remaining = topics.filterNot { topic ->
            runStep("unsubscribe") { gateway.unsubscribeFromTopic(topic) } == true
        }
        val deleted = runStep("deleteToken") { gateway.deleteToken() } == true
        // A deleted token no longer needs topic retries on a replacement token.
        val complete = disabled && dismissed && cleared && deleted
        pushPreferences.saveSubscribedTopics(if (deleted) emptySet() else remaining.toSet())
        pushPreferences.saveToken(null)
        pushPreferences.saveRegisteredToken(null)
        pushPreferences.saveRegisteredDeviceId(null)
        pushPreferences.saveRegisteredUserId(null)
        pushPreferences.setPending(!complete)
        return complete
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