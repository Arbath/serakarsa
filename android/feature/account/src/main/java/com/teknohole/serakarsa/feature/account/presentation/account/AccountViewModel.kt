package com.teknohole.serakarsa.feature.account.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.repository.UserDevice
import com.teknohole.serakarsa.core.domain.usecase.user.GetUserUseCase
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.account.R
import com.teknohole.serakarsa.feature.account.domain.usecase.DeleteAccountDeviceUseCase
import com.teknohole.serakarsa.feature.account.domain.usecase.GetAccountDevicesUseCase
import com.teknohole.serakarsa.feature.account.domain.usecase.LogoutAccountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val getUserUseCase: GetUserUseCase,
    private val logoutAccountUseCase: LogoutAccountUseCase,
    private val getAccountDevicesUseCase: GetAccountDevicesUseCase,
    private val deleteAccountDeviceUseCase: DeleteAccountDeviceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<AccountUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        observeUserProfile()
        fetchUserIfNotExist()
        loadDevices()
    }

    fun loadDevices() = viewModelScope.launch {
        _uiState.update { it.copy(isLoadingDevices = true, devicesErrorMessage = null) }

        when (val result = getAccountDevicesUseCase()) {
            is Resource.Success -> _uiState.update {
                it.copy(
                    isLoadingDevices = false,
                    devices = result.data,
                    devicesErrorMessage = null
                )
            }

            is Resource.Error -> _uiState.update {
                it.copy(
                    isLoadingDevices = false,
                    devicesErrorMessage = result.error.asUiText()
                )
            }

            Resource.Loading -> Unit
        }
    }

    fun deleteDevice(device: UserDevice) = viewModelScope.launch {
        if (_uiState.value.deletingDeviceId != null) return@launch

        _uiState.update { it.copy(deletingDeviceId = device.id) }

        when (val result = deleteAccountDeviceUseCase(device)) {
            is Resource.Success -> {
                _uiState.update { state ->
                    state.copy(
                        deletingDeviceId = null,
                        devices = state.devices.filterNot { it.id == device.id }
                    )
                }
                _uiEvent.send(
                    AccountUiEvent.ShowMessage(
                        UiText.StringResource(R.string.account_device_delete_success)
                    )
                )
            }

            is Resource.Error -> {
                _uiState.update { it.copy(deletingDeviceId = null) }
                _uiEvent.send(
                    AccountUiEvent.ShowMessage(
                        UiText.StringResource(R.string.account_device_delete_failed)
                    )
                )
            }

            Resource.Loading -> Unit
        }
    }

    private fun observeUserProfile() = viewModelScope.launch {
        getUserUseCase.userState.collect { result ->
            when (result) {
                is Resource.Success -> _uiState.update { currentState ->
                    currentState.copy(
                        profile = result.data,
                        isLoading = false
                    )
                }

                is Resource.Error -> _uiState.update { currentState ->
                    currentState.copy(isLoading = false)
                }

                Resource.Loading -> _uiState.update { currentState ->
                    currentState.copy(isLoading = true)
                }

                null -> Unit
            }
        }
    }

    private fun fetchUserIfNotExist() {
        if (getUserUseCase.userState.value !is Resource.Success) {
            viewModelScope.launch {
                getUserUseCase.refreshUser()
            }
        }
    }

    fun logout() = viewModelScope.launch {
        if (_uiState.value.isLoggingOut) return@launch

        _uiState.update { it.copy(isLoggingOut = true) }

        when (val result = logoutAccountUseCase()) {
            is Resource.Success -> {
                _uiState.update { it.copy(isLoggingOut = false) }
                _uiEvent.send(AccountUiEvent.LogoutSuccess)
            }

            is Resource.Error -> {
                _uiState.update { it.copy(isLoggingOut = false) }
                _uiEvent.send(AccountUiEvent.ShowMessage(result.error.asUiText()))
            }

            Resource.Loading -> Unit
        }
    }

    fun toggleNotification(enabled: Boolean) {
        _uiState.update { it.copy(isNotificationEnabled = enabled) }
    }

    fun toggleCriticalTemperatureNotification(enabled: Boolean) {
        _uiState.update { it.copy(isCriticalTemperatureNotificationEnabled = enabled) }
    }

    fun toggleRelayScheduleNotification(enabled: Boolean) {
        _uiState.update { it.copy(isRelayScheduleNotificationEnabled = enabled) }
    }
}
