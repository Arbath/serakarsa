package com.teknohole.serakarsa.core.data.push

import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.core.datastore.PushPreferences
import com.teknohole.serakarsa.core.domain.gateway.PushMessagingGateway
import com.teknohole.serakarsa.core.domain.repository.UserGlobalRepository
import com.teknohole.serakarsa.core.domain.usecase.push.UnregisterPushDeviceUseCase
import com.teknohole.serakarsa.core.domain.usecase.session.LogoutUseCase
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionCleanupManager @Inject constructor(
    private val auth: AuthPreferences,
    private val push: PushPreferences,
    private val users: UserGlobalRepository,
    private val gateway: PushMessagingGateway,
    private val unregister: UnregisterPushDeviceUseCase,
    private val logoutUseCase: LogoutUseCase
) {
    suspend fun logout() {
        val id = auth.session.first().id ?: return
        auth.sessionLock.withLock {
            if (auth.session.first().id != id) return
            auth.beginLogout(id)
            var pending = true
            try {
                withTimeoutOrNull(12_000L) {
                    logoutUseCase(auth.getRefreshToken().first())
                    pending = push.isPending()
                }
            } finally {
                withContext(NonCancellable) {
                    users.clearUser()
                    auth.endSession(id, expired = false, cleanupPending = pending)
                }
            }
        }
    }

    // Runs outside OkHttp's authenticator. No authenticated request is retried here.
    suspend fun recover() = auth.sessionLock.withLock {
        val state = auth.session.first()
        if (state.closing && state.id != null) {
            auth.endSession(requireNotNull(state.id), expired = true)
        }
        val current = auth.session.first()
        val orphan = current.id == null && (push.getToken() != null ||
            push.getRegisteredUserId() != null || push.getSubscribedTopics().isNotEmpty())
        if (current.cleanupPending || orphan) {
            if (current.id == null) users.clearUser()
            if (unregister(unregisterRemote = false)) auth.finishCleanup()
        } else if (current.id == null) {
            runCatching { gateway.setAutoInit(false) }
            gateway.clearNotifications()
        }
    }
}
