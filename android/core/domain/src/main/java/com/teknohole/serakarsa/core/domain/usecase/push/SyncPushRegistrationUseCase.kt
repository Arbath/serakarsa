package com.teknohole.serakarsa.core.domain.usecase.push

import com.teknohole.serakarsa.core.common.log.AppLog
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.datastore.PushPreferences
import com.teknohole.serakarsa.core.domain.gateway.PushMessagingGateway
import com.teknohole.serakarsa.core.domain.model.notification.PushTopic
import com.teknohole.serakarsa.core.domain.repository.PushRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * Sinkronisasi push setelah sesi login terbentuk / saat aplikasi dibuka kembali.
 *
 * Idempotent: langkah yang sudah sukses (token sama, topic sudah ter-subscribe,
 * token sudah terdaftar untuk user yang sama) dilewati. Semua kegagalan ditandai
 * `pending` dan tidak pernah dilempar ke pemanggil — backend belum tersedia bukan
 * error fatal.
 *
 * @param userId user id pemilik sesi, atau null bila profil belum bisa diambil.
 */
class SyncPushRegistrationUseCase @Inject constructor(
    private val gateway: PushMessagingGateway,
    private val pushRepository: PushRepository,
    private val pushPreferences: PushPreferences
) {
    private val mutex = Mutex()

    suspend operator fun invoke(userId: String?): SyncPushResult = mutex.withLock {
        var failed = false

        val token = obtainToken()
        if (token == null) failed = true

        if (token != null && !subscribeTopics(token, userId)) failed = true

        if (token != null && !registerToken(token, userId)) failed = true

        if (userId == null) failed = true

        pushPreferences.setPending(failed)
        SyncPushResult(pending = failed, tokenAvailable = token != null)
    }

    private suspend fun obtainToken(): String? {
        val cached = pushPreferences.getToken()
        val token = runStep("getToken") { gateway.getToken() }
        return when {
            token != null -> {
                if (token != cached) {
                    pushPreferences.saveSubscribedTopics(emptySet())
                    pushPreferences.saveToken(token)
                }
                token
            }

            // Pakai token terakhir yang tersimpan agar sinkronisasi tetap bisa
            // dicoba saat FCM sementara tidak tersedia.
            else -> cached
        }
    }

    private suspend fun subscribeTopics(token: String, userId: String?): Boolean {
        val topics = buildList {
            addAll(PushTopic.defaultTopics())
            userId?.let { add(PushTopic.personal(it)) }
        }

        val alreadySubscribed = pushPreferences.getSubscribedTopics()
        var allSucceeded = true

        for (topic in topics) {
            if (PushTopic.isValid(topic).not()) {
                AppLog.w(TAG, "Nama topic tidak valid, dilewati")
                allSucceeded = false
                continue
            }
            if (topic in alreadySubscribed) continue

            val success = runStep("subscribe") { gateway.subscribeToTopic(topic) } ?: false
            if (success) {
                pushPreferences.saveSubscribedTopics(pushPreferences.getSubscribedTopics() + topic)
            } else {
                allSucceeded = false
            }
        }
        return allSucceeded
    }

    private suspend fun registerToken(token: String, userId: String?): Boolean {
        if (userId == null) return false

        val alreadyRegistered = pushPreferences.getRegisteredToken() == token &&
                pushPreferences.getRegisteredUserId() == userId

        if (alreadyRegistered) return true

        val result = runStep("registerDevice") { pushRepository.registerDevice(token) }
        return when (result) {
            is Resource.Success -> {
                pushPreferences.saveRegisteredToken(token)
                pushPreferences.saveRegisteredUserId(userId)
                pushPreferences.saveRegisteredDeviceId(result.data.deviceId)
                true
            }

            is Resource.Error -> false
            else -> false
        }
    }

    private suspend fun <T> runStep(name: String, block: suspend () -> T): T? =
        try {
            withTimeoutOrNull(STEP_TIMEOUT_MS) { block() }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            // Jangan log isi token; cukup nama langkah dan tipe error.
            AppLog.w(TAG, "Langkah sinkronisasi push '$name' gagal: ${throwable::class.simpleName}")
            null
        }

    private companion object {
        const val TAG = "PushSync"
        const val STEP_TIMEOUT_MS = 10_000L
    }
}

data class SyncPushResult(
    val pending: Boolean,
    val tokenAvailable: Boolean
)