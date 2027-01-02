package com.teknohole.serakarsa.feature.account.presentation.account

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.DummyUser
import com.teknohole.serakarsa.core.domain.model.UpdateProfileRequest
import com.teknohole.serakarsa.core.domain.model.User
import com.teknohole.serakarsa.core.domain.repository.UserGlobalRepository
import com.teknohole.serakarsa.core.domain.usecase.user.GetUserUseCase
import com.teknohole.serakarsa.core.domain.usecase.user.UpdateProfileUseCase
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountEditProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var userRepository: FakeEditableUserRepository
    private lateinit var viewModel: AccountEditProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        userRepository = FakeEditableUserRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() {
        viewModel = AccountEditProfileViewModel(
            getUserUseCase = GetUserUseCase(userRepository),
            updateProfileUseCase = UpdateProfileUseCase(userRepository)
        )
    }

    @Test
    fun editProfile_whenUserAvailable_prefillsForm() = runTest {
        createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(DummyUser.firstName, state.firstName.value)
        assertEquals(DummyUser.lastName, state.lastName.value)
        assertEquals(DummyUser.email, state.email.value)
        assertEquals(DummyUser.gender, state.gender)
        assertFalse(state.isLoadingProfile)
    }

    @Test
    fun editProfile_whenInvalidEmail_showsErrorAndDoesNotSubmit() = runTest {
        createViewModel()
        advanceUntilIdle()

        viewModel.onFieldChanged("bukan-email", AccountEditProfileFieldType.EMAIL)
        viewModel.onSaveClicked()

        assertNotNull(viewModel.uiState.value.email.error)
        assertEquals(0, userRepository.updateCallCount)
    }

    @Test
    fun editProfile_whenSaveSucceeds_emitsSaved() = runTest {
        createViewModel()
        advanceUntilIdle()

        val events = mutableListOf<AccountEditProfileUiEvent>()
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEvent.collect { events.add(it) }
        }

        viewModel.onFieldChanged("Farhan", AccountEditProfileFieldType.FIRST_NAME)
        viewModel.onSaveClicked()
        advanceUntilIdle()

        assertEquals(listOf(AccountEditProfileUiEvent.Saved), events)
        assertFalse(viewModel.uiState.value.isSaving)
        collector.cancel()
    }

    @Test
    fun editProfile_whenSaveFails_emitsShowMessage() = runTest {
        userRepository.updateResult = Resource.Error(NetworkError.RequestFailed)
        createViewModel()
        advanceUntilIdle()

        val events = mutableListOf<AccountEditProfileUiEvent>()
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEvent.collect { events.add(it) }
        }

        viewModel.onSaveClicked()
        advanceUntilIdle()

        assertTrue(events.last() is AccountEditProfileUiEvent.ShowMessage)
        assertFalse(viewModel.uiState.value.isSaving)
        collector.cancel()
    }
}

private class FakeEditableUserRepository : UserGlobalRepository {

    private val _userState = MutableStateFlow<Resource<User, Error>?>(
        Resource.Success(DummyUser)
    )
    override val userState: StateFlow<Resource<User, Error>?> = _userState.asStateFlow()

    var updateResult: Resource<User, Error> = Resource.Success(DummyUser)
    var updateCallCount = 0

    override suspend fun getUser() {
        _userState.value = Resource.Success(DummyUser)
    }

    override suspend fun getCredit() = Unit

    override suspend fun updateUser(
        request: UpdateProfileRequest
    ): Resource<User, Error> {
        updateCallCount++
        val result = updateResult
        if (result is Resource.Success) {
            _userState.value = result
        }
        return result
    }

    override fun clearUser() {
        _userState.value = null
    }
}
