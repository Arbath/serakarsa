package com.teknohole.serakarsa.core.data.bootstrap

import com.teknohole.serakarsa.core.data.push.GlobalPushSync
import com.teknohole.serakarsa.core.data.push.SessionCleanupManager
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

class PushSyncBootstrap @Inject constructor(
    private val auth: AuthPreferences,
    private val cleanup: SessionCleanupManager,
    private val globalPushSync: GlobalPushSync
) {
    fun onAppStart(applicationScope: CoroutineScope) {
        applicationScope.launch {
            auth.session.collectLatest { session ->
                if (session.acceptsPush) {
                    globalPushSync.sync()
                    return@collectLatest
                }

                // A pending cleanup survives process death. Never retry an authenticated DELETE.
                for (wait in listOf(0L, 5_000L, 30_000L, 120_000L)) {
                    delay(wait)
                    try {
                        cleanup.recover()
                        if (!auth.session.first().cleanupPending) break
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        // Retry local cleanup only while this session is still current.
                    }
                }
            }
        }
    }
}
