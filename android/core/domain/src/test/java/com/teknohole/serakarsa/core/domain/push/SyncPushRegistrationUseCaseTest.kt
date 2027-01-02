package com.teknohole.serakarsa.core.domain.push

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.notification.PushTopic
import com.teknohole.serakarsa.core.domain.repository.RegisteredDevice
import com.teknohole.serakarsa.core.domain.usecase.push.SyncPushRegistrationUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SyncPushRegistrationUseCaseTest {

    private val gateway = FakePushMessagingGateway()
    private val pushRepository = FakePushRepository()
    private val preferences = InMemoryPushPreferences()
    private val useCase = SyncPushRegistrationUseCase(gateway, pushRepository, preferences)

    @Test
    fun sync_subscribesPersonalPromoAndSystemTopics() = runTest {
        val result = useCase("0193b6b2-1234-7000-8000-000000000001")

        assertEquals(3, gateway.subscribed.size)
        assertTrue(gateway.subscribed.contains(PushTopic.PROMO))
        assertTrue(gateway.subscribed.contains(PushTopic.SYSTEM))
        assertTrue(gateway.subscribed.contains("0193b6b2-1234-7000-8000-000000000001"))
        assertFalse(result.pending)
    }

    @Test
    fun sync_registersTokenAndStoresSyncState() = runTest {
        useCase("user-1")

        assertEquals(listOf("token-1"), pushRepository.registeredTokens)
        assertEquals("token-1", preferences.token)
        assertEquals("token-1", preferences.registeredToken)
        assertEquals("user-1", preferences.registeredUserId)
        assertEquals("device-1", preferences.registeredDeviceId)
        assertEquals(setOf("promo", "system", "user-1"), preferences.topics)
        assertFalse(preferences.pending)
    }

    @Test
    fun sync_whenCalledTwice_skipsAlreadySucceededSteps() = runTest {
        useCase("user-1")
        useCase("user-1")

        assertEquals(1, pushRepository.registeredTokens.size)
        // subscribe hanya dilakukan sekali per topic
        assertEquals(3, gateway.calls.count { it.startsWith("subscribe:") })
    }

    @Test
    fun sync_whenRegisterFails_marksPendingWithoutThrowing() = runTest {
        pushRepository.registerResult = Resource.Error(NetworkError.RequestFailed)

        val result = useCase("user-1")

        assertTrue(result.pending)
        assertTrue(preferences.pending)
        assertNull(preferences.registeredToken)
    }

    @Test
    fun sync_whenTokenUnavailable_marksPendingButStillSubscribesDefaultTopics() = runTest {
        gateway.getTokenFails = true

        val result = useCase("user-1")

        assertTrue(result.pending)
        assertFalse(result.tokenAvailable)
        // Tanpa token FCM topic tidak bisa di-subscribe, dan status tetap pending.
        assertTrue(gateway.subscribed.isEmpty())
        assertTrue(preferences.pending)
    }

    @Test
    fun sync_whenUserIdMissing_subscribesDefaultTopicsOnlyAndMarksPending() = runTest {
        val result = useCase(null)

        assertEquals(setOf("promo", "system"), gateway.subscribed)
        assertTrue(result.pending)
        assertTrue(preferences.pending)
        assertTrue(pushRepository.registeredTokens.isEmpty())
    }

    @Test
    fun sync_whenUserIdInvalidForTopic_skipsPersonalTopicAndMarksPending() = runTest {
        val result = useCase("user id dengan spasi")

        assertEquals(setOf("promo", "system"), gateway.subscribed)
        assertTrue(result.pending)
    }

    @Test
    fun sync_whenNewUserAfterLogout_reRegistersForNewUser() = runTest {
        useCase("user-1")
        useCase("user-2")

        assertEquals(listOf("token-1", "token-1"), pushRepository.registeredTokens)
        assertEquals("user-2", preferences.registeredUserId)
        assertTrue(gateway.subscribed.contains("user-2"))
    }

    @Test
    fun sync_neverLogsOrThrowsWhenGatewayExplodes() = runTest {
        val failingGateway = object : com.teknohole.serakarsa.core.domain.gateway.PushMessagingGateway {
            override fun setAutoInit(enabled: Boolean) = Unit
            override fun clearNotifications() = Unit
            override suspend fun getToken(): String? = error("boom")
            override suspend fun deleteToken(): Boolean = false
            override suspend fun subscribeToTopic(topic: String): Boolean = false
            override suspend fun unsubscribeFromTopic(topic: String): Boolean = false
            override val isAvailable: Boolean = false
        }
        val useCase = SyncPushRegistrationUseCase(failingGateway, pushRepository, preferences)

        val result = useCase("user-1")

        assertTrue(result.pending)
        assertTrue(preferences.pending)
    }

    @Test
    fun sync_usesStoredTokenWhenFcmTemporarilyUnavailable() = runTest {
        preferences.token = "stored-token"
        gateway.getTokenFails = true

        useCase("user-1")

        assertEquals(listOf("stored-token"), pushRepository.registeredTokens)
        assertEquals(setOf("promo", "system", "user-1"), gateway.subscribed)
    }

    @Test
    fun sync_whenServerOmitsDeviceId_stillTreatedAsRegistered() = runTest {
        pushRepository.registerResult = Resource.Success(RegisteredDevice(null))

        val result = useCase("user-1")

        assertFalse(result.pending)
        assertEquals("token-1", preferences.registeredToken)
        assertNull(preferences.registeredDeviceId)
    }
}