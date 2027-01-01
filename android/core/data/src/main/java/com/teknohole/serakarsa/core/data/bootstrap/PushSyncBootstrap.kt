package com.teknohole.serakarsa.core.data.bootstrap

import com.teknohole.serakarsa.core.data.BuildConfig
import com.teknohole.serakarsa.core.data.push.GlobalPushSync
import com.teknohole.serakarsa.core.domain.gateway.PushMessagingGateway
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Sinkronisasi push saat aplikasi dibuka. Dipanggil dari `Application`, jadi
 * application scope diambil sebagai parameter (tidak ditunggu UI).
 */
class PushSyncBootstrap @Inject constructor(
    private val gateway: PushMessagingGateway,
    private val globalPushSync: GlobalPushSync
) {
    fun onAppStart(applicationScope: CoroutineScope) {
        applicationScope.launch {
            if (BuildConfig.DEBUG) {
                // Token dicetak hanya di debug, untuk uji kirim via Firebase Console.
                gateway.getToken()?.let { android.util.Log.d(TAG, "FCM token debug: $it") }
            }
            globalPushSync.syncIfSessionActiveInBackground()
        }
    }

    private companion object {
        const val TAG = "PushSync"
    }
}