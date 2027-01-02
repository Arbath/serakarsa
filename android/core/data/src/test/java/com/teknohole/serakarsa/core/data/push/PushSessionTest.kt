package com.teknohole.serakarsa.core.data.push

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.teknohole.serakarsa.core.datastore.AuthPreferencesImpl
import com.teknohole.serakarsa.core.datastore.PushPreferencesImpl
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import com.teknohole.serakarsa.core.domain.gateway.PushMessagingGateway
import com.teknohole.serakarsa.core.domain.repository.UserGlobalRepository
import com.teknohole.serakarsa.core.domain.usecase.push.UnregisterPushDeviceUseCase
import com.teknohole.serakarsa.core.domain.usecase.session.LogoutUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class PushSessionTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val auth = AuthPreferencesImpl(context)
    private val push = PushPreferencesImpl(context)
    private val guard = PushDeliveryGuard(auth, push)

    @Test
    fun sessionChangesRejectLateCallbacksAndForeignMessages() = runBlocking {
        auth.saveTokens("a", "refresh-a")
        auth.finishCleanup()
        val first = requireNotNull(auth.session.first().id)
        push.saveRegisteredUserId("alice")
        val received = mutableListOf<String>()
        suspend fun receive(target: String) {
            guard.deliver(NotificationCategory.PERSONAL, mapOf("user_id" to target), null) {
                received.add(it)
            }
        }
        receive("alice")
        auth.beginLogout(first)
        receive("alice")
        auth.endSession(first, expired = false)
        receive("alice")
        auth.saveTokens("b", "refresh-b")
        receive("alice")
        assertFalse(auth.session.first().acceptsPush)
        auth.finishCleanup()
        push.saveRegisteredUserId("bob")
        val second = requireNotNull(auth.session.first().id)
        auth.endSession(first, expired = true)
        assertFalse(auth.replaceTokens(first, "b", "late", "late"))
        receive("alice")
        receive("bob")
        assertEquals(listOf(first, second), received)
        assertEquals("b", auth.getAccessToken().first())
    }

    @Test
    fun successfulRefreshKeepsSessionAndRepeatedExpiryCleansOnce() = runBlocking {
        auth.saveTokens("a", "refresh-a")
        auth.finishCleanup()
        val id = requireNotNull(auth.session.first().id)
        assertTrue(auth.replaceTokens(id, "a", "a2", "refresh-a2"))
        assertEquals(id, auth.session.first().id)
        auth.endSession(id, expired = true)
        val unregister = mock<UnregisterPushDeviceUseCase>()
        whenever(unregister(false)).thenReturn(true)
        val users = mock<UserGlobalRepository>()
        val gateway = mock<PushMessagingGateway>()
        val manager = SessionCleanupManager(auth, push, users, gateway, unregister, mock<LogoutUseCase>())
        manager.recover()
        auth.endSession(id, expired = true)
        manager.recover()
        verify(unregister).invoke(false)
        verify(users).clearUser()
        assertFalse(auth.session.first().cleanupPending)
        assertFalse(auth.session.first().acceptsPush)
    }

    @Test
    fun personalMessagesRequireMatchingRecipientOrTopic() {
        val personal = NotificationCategory.PERSONAL
        assertFalse(matchesRecipient("a", personal, null, null))
        assertFalse(matchesRecipient("a", personal, "b", "a"))
        assertTrue(matchesRecipient("a", personal, null, "a"))
        assertTrue(matchesRecipient("a", NotificationCategory.PROMO, null, "promo"))
        assertFalse(matchesRecipient("a", NotificationCategory.SYSTEM, null, "b"))
    }
}
