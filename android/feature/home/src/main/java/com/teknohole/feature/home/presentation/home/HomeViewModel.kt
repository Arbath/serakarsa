package com.teknohole.feature.home.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.core.common.result.Resource
import com.teknohole.core.common.utils.UiText
import com.teknohole.core.domain.model.ServiceStatus
import com.teknohole.core.domain.usecase.iot.ActivateIotServiceUseCase
import com.teknohole.core.domain.usecase.iot.CheckIotServiceStatusUseCase
import com.teknohole.core.domain.usecase.iot.GetDeviceSensorsUseCase
import com.teknohole.core.domain.usecase.iot.GetDevicesUseCase
import com.teknohole.core.domain.usecase.user.GetUserUseCase
import com.teknohole.designsystem.utils.asUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getUserUseCase: GetUserUseCase,
    private val getIotDevicesUseCase: GetDevicesUseCase,
    private val getDeviceSensorsUseCase: GetDeviceSensorsUseCase,
    private val checkIotServiceStatusUseCase: CheckIotServiceStatusUseCase,
    private val activateIotServiceUseCase: ActivateIotServiceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<HomeUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        observeUserProfile()
        fetchUserIfNotExist()
        fetchIotDevices()
    }

    private fun observeUserProfile() = viewModelScope.launch {
        getUserUseCase.userState.collect { result ->
            when (result) {
                is Resource.Success -> _uiState.update { currentState ->
                    currentState.copy(
                        errorMessage = null,
                        profile = result.data
                    )
                }

                is Resource.Error -> _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = result.error.asUiText()
                    )
                }

                else -> Unit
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

    private fun fetchIotDevices() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        when (val iotDevicesResult = getIotDevicesUseCase(forceRefresh = false)) {
            is Resource.Success -> {
                val uiItems = iotDevicesResult.data.map { device ->
                    HomeIotDeviceUiItem(device, isSensorLoading = true)
                }

                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        iotDevices = uiItems
                    )
                }

                fetchSensorsForDevices(uiItems)
            }

            is Resource.Error -> {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = iotDevicesResult.error.asUiText()
                    )
                }
            }

            Resource.Loading -> Unit
        }
    }

    private fun fetchSensorsForDevices(
        items: List<HomeIotDeviceUiItem>,
        forceRefresh: Boolean = false
    ) {
        items.forEach { item ->
            viewModelScope.launch {
                when (val sensorResult =
                    getDeviceSensorsUseCase(forceRefresh, id = item.device.id)) {
                    is Resource.Success -> {
                        updateDeviceSensorState(item.device.id) { currentItem ->
                            currentItem.copy(
                                isSensorLoading = false,
                                sensors = sensorResult.data,
                                sensorErrorMessage = null
                            )
                        }
                    }

                    is Resource.Error -> {
                        updateDeviceSensorState(item.device.id) { currentItem ->
                            currentItem.copy(
                                isSensorLoading = false,
                                sensorErrorMessage = sensorResult.error.asUiText()
                            )
                        }
                    }

                    Resource.Loading -> Unit
                }
            }
        }
    }

    private fun updateDeviceSensorState(
        deviceId: String, updateLogic: (HomeIotDeviceUiItem) -> HomeIotDeviceUiItem
    ) {
        _uiState.update { currentState ->
            val updatedDevices = currentState.iotDevices.map { item ->
                if (item.device.id == deviceId) {
                    updateLogic(item)
                } else {
                    item
                }
            }
            currentState.copy(iotDevices = updatedDevices)
        }
    }

    fun refreshHomeData() = viewModelScope.launch {
        _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }

        launch { getUserUseCase.refreshUser() }

        when (val iotDevicesResult = getIotDevicesUseCase(forceRefresh = true)) {
            is Resource.Success -> {
                val uiItems = iotDevicesResult.data.map {
                    HomeIotDeviceUiItem(device = it, isSensorLoading = true)
                }
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        iotDevices = uiItems
                    )
                }
                fetchSensorsForDevices(uiItems, forceRefresh = true)
            }

            is Resource.Error -> _uiState.update {
                it.copy(
                    isRefreshing = false,
                    errorMessage = iotDevicesResult.error.asUiText()
                )
            }

            Resource.Loading -> Unit
        }
    }

    fun onIotServiceClick() = viewModelScope.launch {
        // 1. Nyalakan loading & bersihkan error lama
        _uiState.update { it.copy(isLoadingCheckIotService = true, errorMessage = null) }

        when (val result = checkIotServiceStatusUseCase()) {
            is Resource.Success -> {
                when (result.data) {
                    ServiceStatus.ACTIVE -> {
                        _uiState.update { it.copy(isLoadingCheckIotService = false) }
                        _uiEvent.send(HomeUiEvent.NavigateToIotDashboard) // Kirim event navigasi
                    }

                    ServiceStatus.INACTIVE -> {
                        // Pindah ke fungsi terpisah agar tidak terlalu menjorok ke dalam (Pyramid of Doom)
                        handleActivation()
                    }

                    ServiceStatus.BANNED -> {
                        _uiState.update {
                            it.copy(
                                isLoadingCheckIotService = false,
                                errorMessage = UiText.DynamicString("Layanan diblokir sistem, hubungi admin.")
                            )
                        }
                    }
                }
            }

            is Resource.Error -> {
                _uiState.update {
                    it.copy(
                        isLoadingCheckIotService = false,
                        errorMessage = result.error.asUiText()
                    )
                }
            }

            Resource.Loading -> Unit
        }
    }

    fun onIotDeviceClick(deviceId: String) = viewModelScope.launch {
        _uiState.update { it.copy(isLoadingCheckIotService = true, errorMessage = null) }

        when (val result = checkIotServiceStatusUseCase()) {
            is Resource.Success -> {
                when (result.data) {
                    ServiceStatus.ACTIVE -> {
                        _uiState.update { it.copy(isLoadingCheckIotService = false) }
                        _uiEvent.send(HomeUiEvent.NavigateToDetailIot(deviceId))
                    }

                    ServiceStatus.INACTIVE -> {
                        handleActivation()
                    }

                    ServiceStatus.BANNED -> {
                        _uiState.update {
                            it.copy(
                                isLoadingCheckIotService = false,
                                errorMessage = UiText.DynamicString("Layanan diblokir sistem, hubungi admin.")
                            )
                        }
                    }
                }
            }

            is Resource.Error -> _uiState.update {
                it.copy(
                    isLoadingCheckIotService = false,
                    errorMessage = result.error.asUiText()
                )
            }

            Resource.Loading -> Unit
        }
    }

    // Fungsi khusus untuk menangani aktivasi
    private suspend fun handleActivation() {
        when (val activationResult = activateIotServiceUseCase()) {
            is Resource.Success -> {
                when (activationResult.data) {
                    ServiceStatus.ACTIVE -> {
                        _uiState.update { it.copy(isLoadingCheckIotService = false) }
                        _uiEvent.send(HomeUiEvent.NavigateToIotDashboard)
                    }

                    ServiceStatus.INACTIVE -> _uiState.update {
                        it.copy(
                            isLoadingCheckIotService = false,
                            errorMessage = UiText.DynamicString("Gagal mengaktifkan layanan")
                        )
                    }

                    ServiceStatus.BANNED -> _uiState.update {
                        it.copy(
                            isLoadingCheckIotService = false,
                            errorMessage = UiText.DynamicString("Layanan diblokir sistem saat aktivasi.")
                        )
                    }
                }
            }

            is Resource.Error -> _uiState.update {
                it.copy(
                    isLoadingCheckIotService = false,
                    errorMessage = activationResult.error.asUiText()
                )
            }

            Resource.Loading -> Unit
        }
    }


    fun toggleCreditVisibility() {
        _uiState.update { currentState ->
            currentState.copy(isCreditVisible = !currentState.isCreditVisible)
        }
    }

    fun selectService(service: MyTeknoholeServices) {
        _uiState.update { currentState ->
            currentState.copy(starredService = service)
        }
    }
}
