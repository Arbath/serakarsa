package com.teknohole.serakarsa.feature.home

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.DummyUser
import com.teknohole.serakarsa.core.domain.model.ServiceStatus
import com.teknohole.serakarsa.core.domain.model.User
import com.teknohole.serakarsa.core.domain.usecase.iot.ActivateIotServiceUseCase
import com.teknohole.serakarsa.core.domain.usecase.iot.CheckIotServiceStatusUseCase
import com.teknohole.serakarsa.core.domain.usecase.user.GetUserUseCase
import com.teknohole.serakarsa.feature.home.presentation.home.HomeUiEvent
import com.teknohole.serakarsa.feature.home.presentation.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val mockUserState = MutableStateFlow<Resource<User, Error>?>(Resource.Success(DummyUser))
    private lateinit var getUserUseCase: GetUserUseCase
    private lateinit var checkIotServiceStatusUseCase: CheckIotServiceStatusUseCase
    private lateinit var activateIotServiceUseCase: ActivateIotServiceUseCase

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        getUserUseCase = mock {
            on { userState } doReturn mockUserState
        }
        checkIotServiceStatusUseCase = mock()
        activateIotServiceUseCase = mock()
        viewModel = HomeViewModel(getUserUseCase, checkIotServiceStatusUseCase, activateIotServiceUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsProfileForAiChat() = runTest {
        advanceUntilIdle()
        assertEquals(DummyUser, viewModel.uiState.value.profile)
    }

    @Test
    fun opensSelectedDeviceDirectly() = runTest {
        whenever(checkIotServiceStatusUseCase()).thenReturn(Resource.Success(ServiceStatus.ACTIVE))
        viewModel.onIotDeviceClick("device-1")
        assertEquals(HomeUiEvent.NavigateToDetailIot("device-1"), viewModel.uiEvent.first())
    }

    @Test
    fun opensSelectedDeviceAfterActivation() = runTest {
        whenever(checkIotServiceStatusUseCase()).thenReturn(Resource.Success(ServiceStatus.INACTIVE))
        whenever(activateIotServiceUseCase()).thenReturn(Resource.Success(ServiceStatus.ACTIVE))
        viewModel.onIotDeviceClick("device-2")
        assertEquals(HomeUiEvent.NavigateToDetailIot("device-2"), viewModel.uiEvent.first())
    }

    @Test
    fun blockedDeviceShowsErrorAndEndsCheck() = runTest {
        whenever(checkIotServiceStatusUseCase()).thenReturn(Resource.Success(ServiceStatus.BANNED))
        viewModel.onIotDeviceClick("blocked")
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoadingCheckIotService)
    }
}
