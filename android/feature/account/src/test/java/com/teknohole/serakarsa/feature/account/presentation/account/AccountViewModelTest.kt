package com.teknohole.serakarsa.feature.account.presentation.account

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.DummyUser
import com.teknohole.serakarsa.core.domain.model.UpdateProfileRequest
import com.teknohole.serakarsa.core.domain.model.User
import com.teknohole.serakarsa.core.domain.repository.UserDevice
import com.teknohole.serakarsa.core.domain.repository.UserGlobalRepository
import com.teknohole.serakarsa.core.domain.usecase.user.GetUserUseCase
import com.teknohole.serakarsa.feature.account.domain.repository.AccountRepository
import com.teknohole.serakarsa.feature.account.domain.usecase.DeleteAccountDeviceUseCase
import com.teknohole.serakarsa.feature.account.domain.usecase.GetAccountDevicesUseCase
import com.teknohole.serakarsa.feature.account.domain.usecase.LogoutAccountUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var userRepository: FakeUserGlobalRepository
    private lateinit var accountRepository: FakeAccountRepository
    private lateinit var viewModel: AccountViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        userRepository = FakeUserGlobalRepository(Resource.Success(DummyUser))
        accountRepository = FakeAccountRepository(Resource.Success(Unit))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() {
        viewModel = AccountViewModel(
            getUserUseCase = GetUserUseCase(userRepository),
            logoutAccountUseCase = LogoutAccountUseCase(accountRepository),
            getAccountDevicesUseCase = GetAccountDevicesUseCase(accountRepository),
            deleteAccountDeviceUseCase = DeleteAccountDeviceUseCase(accountRepository)
        )
    }

    @Test
    fun account_whenUserAvailable_showsProfile() = runTest {
        createViewModel()
        advanceUntilIdle()

        assertEquals(DummyUser, viewModel.uiState.value.profile)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun toggleNotification_updatesAllSwitches() = runTest {
        createViewModel()
        advanceUntilIdle()

        viewModel.toggleNotification(false)
        viewModel.toggleCriticalTemperatureNotification(false)
        viewModel.toggleRelayScheduleNotification(false)

        val state = viewModel.uiState.value
        assertFalse(state.isNotificationEnabled)
        assertFalse(state.isCriticalTemperatureNotificationEnabled)
        assertFalse(state.isRelayScheduleNotificationEnabled)
    }

    @Test
    fun logout_whenSuccess_emitsLogoutSuccess() = runTest {
        createViewModel()
        val events = mutableListOf<AccountUiEvent>()
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEvent.collect { events.add(it) }
        }

        viewModel.logout()
        advanceUntilIdle()

        assertEquals(listOf(AccountUiEvent.LogoutSuccess), events)
        assertFalse(viewModel.uiState.value.isLoggingOut)
        collector.cancel()
    }

    @Test
    fun logout_whenError_emitsShowMessage() = runTest {
        accountRepository.result = Resource.Error(NetworkError.RequestFailed)
        createViewModel()
        val events = mutableListOf<AccountUiEvent>()
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEvent.collect { events.add(it) }
        }

        viewModel.logout()
        advanceUntilIdle()

        assertTrue(events.last() is AccountUiEvent.ShowMessage)
        assertFalse(viewModel.uiState.value.isLoggingOut)
        collector.cancel()
    }
}

private class FakeUserGlobalRepository(
    initialState: Resource<User, Error>?
) : UserGlobalRepository {

    private val _userState = MutableStateFlow(initialState)
    override val userState: StateFlow<Resource<User, Error>?> = _userState.asStateFlow()

    override suspend fun getUser() {
        _userState.value = Resource.Success(DummyUser)
    }

    override suspend fun getCredit() = Unit

    override suspend fun updateUser(
        request: UpdateProfileRequest
    ): Resource<User, Error> = Resource.Success(DummyUser)

    override fun clearUser() {
        _userState.value = null
    }
}

private class FakeAccountRepository(
    var result: Resource<Unit, Error>
) : AccountRepository {

    var devices: List<UserDevice> = emptyList()
    val deletedIds = mutableListOf<String>()

    override suspend fun logout(): Resource<Unit, Error> = result

    override suspend fun getDevices(): Resource<List<UserDevice>, Error> =
        Resource.Success(devices)

    override suspend fun deleteDevice(device: UserDevice): Resource<Unit, Error> {
        deletedIds += device.id
        devices = devices.filterNot { it.id == device.id }
        return Resource.Success(Unit)
    }
}
