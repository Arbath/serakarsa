package com.teknohole.serakarsa.core.data.source.push

import android.content.Context
import android.util.Log
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.tasks.Task
import com.google.firebase.messaging.FirebaseMessaging
import com.teknohole.serakarsa.core.domain.gateway.PushMessagingGateway
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executor
import javax.inject.Inject
import kotlin.coroutines.resume

/**
 * Semua panggilan FCM dibungkus try/catch karena Play Services bisa tidak ada
 * (emulator tanpa Google APIs) atau gagal mengembalikan token.
 */
class FirebasePushMessagingGateway @Inject constructor(
    @ApplicationContext private val context: Context,
    private val googleApiAvailability: GoogleApiAvailability
) : PushMessagingGateway {

    override fun setAutoInit(enabled: Boolean) {
        FirebaseMessaging.getInstance().isAutoInitEnabled = enabled
    }

    override fun clearNotifications() {
        context.getSystemService(android.app.NotificationManager::class.java).cancelAll()
    }

    override val isAvailable: Boolean
        get() = playServicesStatus() == ConnectionResult.SUCCESS

    override suspend fun getToken(): String? =
        runCatchingStep("getToken") {
            FirebaseMessaging.getInstance().token.awaitResult(directExecutor())
        }?.takeIf { it.isNotBlank() }

    override suspend fun deleteToken(): Boolean =
        runCatchingStep("deleteToken") {
            FirebaseMessaging.getInstance().deleteToken().awaitCompletion(directExecutor())
        } ?: false

    override suspend fun subscribeToTopic(topic: String): Boolean =
        runCatchingStep("subscribe") {
            FirebaseMessaging.getInstance().subscribeToTopic(topic)
                .awaitCompletion(directExecutor())
        } ?: false

    override suspend fun unsubscribeFromTopic(topic: String): Boolean =
        runCatchingStep("unsubscribe") {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
                .awaitCompletion(directExecutor())
        } ?: false

    private suspend fun <T> Task<T>.awaitResult(executor: Executor): T? =
        suspendCancellableCoroutine { continuation ->
            addOnCompleteListener(executor) { task ->
                if (task.isSuccessful) {
                    continuation.resume(task.result)
                } else {
                    Log.w(TAG, "Task FCM gagal: ${task.exception?.javaClass?.simpleName}")
                    continuation.resume(null)
                }
            }
        }

    private suspend fun Task<Void>.awaitCompletion(executor: Executor): Boolean =
        suspendCancellableCoroutine { continuation ->
            addOnCompleteListener(executor) { task ->
                if (!task.isSuccessful) {
                    Log.w(TAG, "Task FCM gagal: ${task.exception?.javaClass?.simpleName}")
                }
                continuation.resume(task.isSuccessful)
            }
        }

    /**
     * Theme AppCompat memasang executor Task kustom yang hanya berjalan saat
     * Activity aktif. Jalankan listener langsung agar sinkronisasi push yang
     * berjalan di background tidak menggantung.
     */
    private fun directExecutor(): Executor = Executor { it.run() }

    private suspend fun <T> runCatchingStep(name: String, block: suspend () -> T): T? =
        try {
            block()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            Log.w(TAG, "FCM '$name' gagal: ${throwable::class.simpleName}")
            null
        }

    private fun playServicesStatus(): Int = try {
        googleApiAvailability.isGooglePlayServicesAvailable(context)
    } catch (_: Throwable) {
        ConnectionResult.SERVICE_MISSING
    }

    private companion object {
        const val TAG = "PushGateway"
    }
}