package com.teknohole.serakarsa.core.domain.push

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.repository.SessionRepository
import com.teknohole.serakarsa.core.domain.usecase.push.UnregisterPushDeviceUseCase
import com.teknohole.serakarsa.core.domain.usecase.session.LogoutUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LogoutUseCaseTest {

    private val gateway = FakePushMessagingGateway()
    private val pushRepository = FakePushRepository()
    private val pushPreferences = InMemoryPushPreferences()
    private val inbox = InMemoryInboxPreferences()

    private fun buildLogoutUseCase(
        sessionResult: Resource<Unit, Error> = Resource.Success(Unit),
        sessionHook: (() -> Unit)? = null
    ): LogoutUseCase {
        val session = object : SessionRepository {
            override suspend fun logout(refreshToken: String): Resource<Unit, Error> {
                sessionHook?.invoke()
                return sessionResult
            }
        }
        val unregister = UnregisterPushDeviceUseCase(gateway, pushRepository, pushPreferences, inbox)
        return LogoutUseCase(session, unregister)
    }

    @Test
    fun expiredSession_cleansLocallyWithoutAuthenticatedRequest() = runTest {
        pushPreferences.registeredDeviceId = "old"
        pushPreferences.registeredUserId = "a"
        pushPreferences.topics = setOf("promo", "system", "a")
        val cleanup = UnregisterPushDeviceUseCase(gateway, pushRepository, pushPreferences, inbox)
        assertTrue(cleanup(unregisterRemote = false))
        assertTrue(pushRepository.unregisteredIds.isEmpty())
        assertEquals(listOf("autoInit:false", "clearNotifications"), gateway.calls.take(2))
        assertTrue(inbox.cleared)
        assertNull(pushPreferences.registeredUserId)
        assertTrue(pushPreferences.topics.isEmpty())
    }

    @Test
    fun timeout_preservesOnlyPendingLocalWorkForRetry() = runTest {
        gateway.neverCompletes = true
        pushPreferences.registeredDeviceId = "old"
        pushPreferences.topics = setOf("a")
        val cleanup = UnregisterPushDeviceUseCase(gateway, pushRepository, pushPreferences, inbox)
        assertFalse(cleanup())
        assertTrue(pushPreferences.pending)
        assertTrue(inbox.cleared)
        gateway.neverCompletes = false
        assertTrue(cleanup(unregisterRemote = false))
        assertFalse(pushPreferences.pending)
        assertEquals(listOf("old"), pushRepository.unregisteredIds)
    }

    @Test
    fun logout_unregistersPushBeforeSessionIsCleared() = runTest {
        pushPreferences.token = "token-1"
        pushPreferences.registeredDeviceId = "device-1"
        pushPreferences.topics = setOf("promo", "system", "user-1")

        var stateWhenSessionCleared: List<String>? = null
        val useCase = buildLogoutUseCase(sessionHook = {
            stateWhenSessionCleared = gateway.calls.toList()
            assertNull(pushPreferences.token)
            assertTrue(inbox.cleared)
        })

        val result = useCase("refresh-token")

        assertEquals(Resource.Success(Unit), result)
        assertEquals(listOf("device-1"), pushRepository.unregisteredIds)
        assertTrue(stateWhenSessionCleared!!.contains("deleteToken"))
    }

    @Test
    fun logout_unsubscribesStoredTopicsAndDeletesToken() = runTest {
        pushPreferences.token = "token-1"
        pushPreferences.topics = setOf("promo", "system")

        buildLogoutUseCase()("refresh-token")

        assertTrue(gateway.subscribed.isEmpty())
        assertEquals(
            setOf("promo", "system"),
            gateway.calls.filter { it.startsWith("unsubscribe:") }
                .map { it.removePrefix("unsubscribe:") }.toSet()
        )
        assertTrue(gateway.calls.contains("deleteToken"))
        assertNull(pushPreferences.token)
        assertNull(pushPreferences.registeredDeviceId)
        assertTrue(pushPreferences.topics.isEmpty())
        assertTrue(inbox.cleared)
    }

    @Test
    fun logout_whenRegisterEndpointFails_stillLogsOut() = runTest {
        pushPreferences.token = "token-1"
        pushPreferences.registeredDeviceId = "device-1"
        pushRepository.unregisterResult = Resource.Error(NetworkError.RequestFailed)

        val result = buildLogoutUseCase()("refresh-token")

        assertEquals(Resource.Success(Unit), result)
        assertEquals(listOf("device-1"), pushRepository.unregisteredIds)
        assertTrue(gateway.calls.contains("deleteToken"))
    }

    @Test
    fun logout_whenUnsubscribeFails_tokenStillDeletedAndInboxCleared() = runTest {
        pushPreferences.token = "token-1"
        pushPreferences.topics = setOf("promo", "system")
        gateway.failUnsubscribe = true

        val result = buildLogoutUseCase()("refresh-token")

        assertEquals(Resource.Success(Unit), result)
        assertTrue(gateway.calls.contains("deleteToken"))
        assertTrue(inbox.cleared)
    }

    @Test
    fun logout_whenPushCleanupTimesOut_stillCompletes() = runTest {
        gateway.neverCompletes = true
        pushPreferences.token = "token-1"
        pushPreferences.topics = setOf("promo")

        val result = buildLogoutUseCase(
            sessionHook = { assertTrue("timeout harus dilewati", true) }
        )("refresh-token")

        assertEquals(Resource.Success(Unit), result)
        assertTrue(inbox.cleared)
    }

    @Test
    fun logout_whenSessionFails_returnsOriginalErrorAndPushAlreadyCleaned() = runTest {
        pushPreferences.token = "token-1"

        val result = buildLogoutUseCase(Resource.Error(NetworkError.ServerError))("refresh-token")

        assertEquals(Resource.Error(NetworkError.ServerError), result)
        assertTrue(inbox.cleared)
        assertFalse(gateway.calls.isEmpty())
    }

    @Test
    fun logout_withoutStoredPushState_stillRunsSessionLogout() = runTest {
        val result = buildLogoutUseCase()("refresh-token")

        assertEquals(Resource.Success(Unit), result)
        assertTrue(pushRepository.unregisteredIds.isEmpty())
        assertTrue(inbox.cleared)
    }
}