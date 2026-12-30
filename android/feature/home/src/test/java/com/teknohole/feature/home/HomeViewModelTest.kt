package com.teknohole.feature.home

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.core.domain.model.DummyUser
import com.teknohole.core.domain.model.User
import com.teknohole.core.domain.model.iot.DummyIoTDevices
import com.teknohole.core.domain.usecase.iot.ActivateIotServiceUseCase
import com.teknohole.core.domain.usecase.iot.CheckIotServiceStatusUseCase
import com.teknohole.core.domain.usecase.iot.GetDeviceSensorsUseCase
import com.teknohole.core.domain.usecase.iot.GetDevicesUseCase
import com.teknohole.core.domain.usecase.user.GetUserUseCase
import com.teknohole.feature.home.presentation.home.HomeViewModel
import com.teknohole.feature.home.presentation.home.MyTeknoholeServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val mockUserState = MutableStateFlow<Resource<User, Error>?>(Resource.Success(DummyUser))
    private lateinit var getUserUseCase: GetUserUseCase
    private lateinit var getIotDevicesUseCase: GetDevicesUseCase
    private lateinit var getDeviceSensorsUseCase: GetDeviceSensorsUseCase
    private lateinit var checkIotServiceStatusUseCase: CheckIotServiceStatusUseCase
    private lateinit var activateIotServiceUseCase: ActivateIotServiceUseCase

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        getUserUseCase = mock {
            on { userState } doReturn mockUserState
        }
        getIotDevicesUseCase = mock()
        getDeviceSensorsUseCase = mock()
        checkIotServiceStatusUseCase = mock()
        activateIotServiceUseCase = mock()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialUiState_isDefault() = runTest {
        whenever(getIotDevicesUseCase(any())).thenReturn(Resource.Success(DummyIoTDevices))
        whenever(getDeviceSensorsUseCase(any(), any())).thenReturn(Resource.Success(emptyList()))

        viewModel = HomeViewModel(
            getUserUseCase,
            getIotDevicesUseCase,
            getDeviceSensorsUseCase,
            checkIotServiceStatusUseCase,
            activateIotServiceUseCase
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isCreditVisible)
        assertEquals(MyTeknoholeServices.IOT, state.starredService)
        assertEquals(DummyIoTDevices.size, state.iotDevices.size)
        assertEquals(DummyUser, state.profile)
    }

    @Test
    fun toggleCreditVisibility_togglesBoolean() = runTest {
        whenever(getIotDevicesUseCase(any())).thenReturn(Resource.Success(emptyList()))
        whenever(getDeviceSensorsUseCase(any(), any())).thenReturn(Resource.Success(emptyList()))

        viewModel = HomeViewModel(
            getUserUseCase,
            getIotDevicesUseCase,
            getDeviceSensorsUseCase,
            checkIotServiceStatusUseCase,
            activateIotServiceUseCase
        )

        assertFalse(viewModel.uiState.value.isCreditVisible)
        viewModel.toggleCreditVisibility()
        assertTrue(viewModel.uiState.value.isCreditVisible)
        viewModel.toggleCreditVisibility()
        assertFalse(viewModel.uiState.value.isCreditVisible)
    }

    @Test
    fun selectService_updatesStarredService() = runTest {
        whenever(getIotDevicesUseCase(any())).thenReturn(Resource.Success(emptyList()))
        whenever(getDeviceSensorsUseCase(any(), any())).thenReturn(Resource.Success(emptyList()))

        viewModel = HomeViewModel(
            getUserUseCase,
            getIotDevicesUseCase,
            getDeviceSensorsUseCase,
            checkIotServiceStatusUseCase,
            activateIotServiceUseCase
        )

        assertEquals(MyTeknoholeServices.IOT, viewModel.uiState.value.starredService)
        viewModel.selectService(MyTeknoholeServices.HOSTING)
        assertEquals(MyTeknoholeServices.HOSTING, viewModel.uiState.value.starredService)
        viewModel.selectService(MyTeknoholeServices.WEBSITE)
        assertEquals(MyTeknoholeServices.WEBSITE, viewModel.uiState.value.starredService)
    }
}
