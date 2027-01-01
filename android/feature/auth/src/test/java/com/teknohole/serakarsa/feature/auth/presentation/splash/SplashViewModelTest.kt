package com.teknohole.serakarsa.feature.auth.presentation.splash

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.DummyUser
import com.teknohole.serakarsa.core.domain.model.User
import com.teknohole.serakarsa.core.domain.model.UserStatus
import com.teknohole.serakarsa.core.domain.repository.UserGlobalRepository
import com.teknohole.serakarsa.core.domain.usecase.user.GetUserUseCase
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {
    private val user = MutableStateFlow<Resource<User, Error>?>(null)
    private val preferences = mock<AuthPreferences>()
    private val repository = mock<UserGlobalRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        whenever(preferences.getAccessToken()).thenReturn(flowOf("token"))
        whenever(repository.userState).thenReturn(user)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun missingTokensOpenLoginWithoutNetwork() = runTest {
        whenever(preferences.getAccessToken()).thenReturn(flowOf(null))
        whenever(preferences.getRefreshToken()).thenReturn(flowOf(null))
        val model = SplashViewModel(GetUserUseCase(repository), preferences)
        advanceUntilIdle()
        assertTrue(model.uiState.value is SplashState.GoToLogin)
        verify(repository, never()).getUser()
    }

    @Test
    fun activeAccountStartsAtHomeAndLaterProfileChangesDoNotRestartNavigation() = runTest {
        user.value = Resource.Success(DummyUser)
        val model = SplashViewModel(GetUserUseCase(repository), preferences)
        assertEquals(SplashState.Loading, model.uiState.value)
        advanceUntilIdle()
        assertEquals(SplashState.GoToHome, model.uiState.value)
        user.value = null
        advanceUntilIdle()
        assertEquals(SplashState.GoToHome, model.uiState.value)
    }

    @Test
    fun expiredSessionOrRestrictedAccountStartsAtLogin() = runTest {
        for (result in listOf(
            Resource.Error(NetworkError.Unauthorized),
            Resource.Success(DummyUser.copy(status = UserStatus.BANNED)),
            Resource.Success(DummyUser.copy(status = UserStatus.INACTIVE))
        )) {
            user.value = result
            val model = SplashViewModel(GetUserUseCase(repository), preferences)
            advanceUntilIdle()
            assertTrue(model.uiState.value is SplashState.GoToLogin)
        }
    }

    @Test
    fun timeoutReleasesSplashAndRetryCanOpenHome() = runTest {
        val slowRepository = object : UserGlobalRepository by repository {
            var slow = true
            override suspend fun getUser() {
                if (slow) delay(60_000)
                user.value = Resource.Success(DummyUser)
            }
        }
        val model = SplashViewModel(GetUserUseCase(slowRepository), preferences)
        advanceUntilIdle()
        assertTrue(model.uiState.value is SplashState.Error)
        slowRepository.slow = false
        model.retry()
        assertTrue((model.uiState.value as SplashState.Error).isRetrying)
        advanceUntilIdle()
        assertEquals(SplashState.GoToHome, model.uiState.value)
    }
}
