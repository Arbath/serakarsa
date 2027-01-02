package com.teknohole.serakarsa.feature.iot.presentation.dashboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.common.utils.dataOrNull
import com.teknohole.serakarsa.core.common.utils.mapData
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.core.domain.model.iot.request.UpdateDeviceRequest
import com.teknohole.serakarsa.core.domain.usecase.iot.GetDeviceSensorsUseCase
import com.teknohole.serakarsa.core.domain.usecase.iot.GetDevicesUseCase
import com.teknohole.serakarsa.core.domain.usecase.iot.UpdateDeviceByIdUseCase
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.iot.R
import com.teknohole.serakarsa.feature.iot.domain.usecase.validation.ValidateDeviceNameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.teknohole.serakarsa.core.designsystem.R as CoreR

@HiltViewModel
class IotDashboardViewModel @Inject constructor(
    private val getIotDevicesUseCase: GetDevicesUseCase,
    private val getDeviceSensorsUseCase: GetDeviceSensorsUseCase,
    private val updateDeviceByIdUseCase: UpdateDeviceByIdUseCase,

    private val validateDeviceNameUseCase: ValidateDeviceNameUseCase,

    ) : ViewModel() {
    private val _uiState = MutableStateFlow(IotDashboardUiState())
    val uiState: StateFlow<IotDashboardUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<IotDashboardUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    private fun trySendUiEvent(event: IotDashboardUiEvent) {
        val result = _uiEvent.trySend(event)

        if (result.isFailure) {
            Log.w("IotDashboardViewModel", "failed to send UI event: $event")
        }
    }

    init {
        fetchIotDevices()
    }

    fun onDeviceDeleted(deletedDeviceId: String) {
        _uiState.update { state ->
            state.copy(
                devicesState = state.devicesState.mapData { devices ->
                    devices.filterNot { item -> item.device.id == deletedDeviceId }
                }
            )
        }

        trySendUiEvent(
            IotDashboardUiEvent.ShowSuccessSnackbar(
                message = UiText.StringResource(R.string.iot_success_delete_device)
            )
        )

    }


    fun fetchIotDevices(
        forceRefresh: Boolean = false
    ) = viewModelScope.launch {
        _uiState.update { state ->
            state.copy(
                devicesState = UiResource.Loading(
                    previousData = state.devicesState.dataOrNull()
                )
            )
        }

        when (val iotDevicesResult = getIotDevicesUseCase(forceRefresh = forceRefresh)) {
            is Resource.Success -> {
                val previousItems = _uiState.value.devicesState.dataOrNull().orEmpty()
                val previousItemsById = previousItems.associateBy { it.device.id }

                val uiItems = iotDevicesResult.data.map { device ->
                    val previousItem = previousItemsById[device.id]

                    IotDeviceUiItem(
                        device = device,
                        sensorsState = previousItem?.sensorsState ?: UiResource.Loading()
                    )
                }

                _uiState.update { state ->
                    state.copy(
                        devicesState = UiResource.Success(
                            uiItems
                        )
                    )
                }

                fetchSensorsForDevices(items = uiItems, forceRefresh = forceRefresh)
            }

            is Resource.Error -> {
                val errorMessage = iotDevicesResult.error.asUiText()
                val prevData = _uiState.value.devicesState.dataOrNull()

                _uiState.update { state ->
                    state.copy(
                        devicesState = UiResource.Error(
                            message = errorMessage,
                            previousData = prevData
                        )
                    )
                }

                if (prevData != null) {
                    trySendUiEvent(
                        IotDashboardUiEvent.ShowErrorSnackbar(
                            message = errorMessage
                        )
                    )
                }
            }

            Resource.Loading -> Unit
        }
    }

    private fun fetchSensorsForDevices(
        items: List<IotDeviceUiItem>,
        forceRefresh: Boolean = false
    ) {
        items.forEach { item ->
            viewModelScope.launch {
                updateDeviceSensorState(item.device.id) {
                    it.copy(
                        sensorsState = UiResource.Loading(
                            previousData = it.sensorsState.dataOrNull()
                        )
                    )
                }

                when (val sensorResult =
                    getDeviceSensorsUseCase(forceRefresh = forceRefresh, id = item.device.id)) {
                    is Resource.Success -> {
                        updateDeviceSensorState(item.device.id) { currentItem ->
                            currentItem.copy(
                                sensorsState = UiResource.Success(sensorResult.data),
                            )
                        }
                    }

                    is Resource.Error -> {
                        val errorMessage = sensorResult.error.asUiText()
                        val prevData = _uiState.value.devicesState.dataOrNull()?.firstOrNull {
                            it.device.id == item.device.id
                        }?.sensorsState?.dataOrNull()

                        updateDeviceSensorState(item.device.id) { currentItem ->
                            currentItem.copy(
                                sensorsState = UiResource.Error(
                                    message = errorMessage,
                                    previousData = currentItem.sensorsState.dataOrNull()
                                ),
                            )
                        }

                        if (prevData != null) {
                            trySendUiEvent(
                                IotDashboardUiEvent.ShowErrorSnackbar(
                                    message = errorMessage
                                )
                            )
                        }
                    }

                    Resource.Loading -> Unit
                }
            }
        }
    }


    private fun updateDeviceSensorState(
        deviceId: String,
        updateLogic: (IotDeviceUiItem) -> IotDeviceUiItem
    ) {
        _uiState.update { currentState ->
            val updatedDevices = currentState.devicesState.mapData { devices ->
                devices.map { item ->
                    if (item.device.id == deviceId) {
                        updateLogic(item)
                    } else {
                        item
                    }
                }
            }
            currentState.copy(devicesState = updatedDevices)
        }
    }

    fun submitUpdateDevice() {
        val currentState = _uiState.value

        if (currentState.isUpdatingDeviceName) return
        val deviceId = currentState.editingDeviceId ?: return

        val newName = currentState.nameUpdateForm.value.trim()

        val validationResult = validateDeviceNameUseCase(newName)
        if (!validationResult.successful) {
            _uiState.update { state ->
                state.copy(
                    nameUpdateForm = state.nameUpdateForm.copy(
                        error = validationResult.errorMessage,
                        isTouched = true
                    )
                )
            }

            trySendUiEvent(
                IotDashboardUiEvent.ShowWarningSnackbar(
                    message = validationResult.errorMessage
                        ?: UiText.StringResource(CoreR.string.core_error_invalid_form)
                )
            )
            return
        }

        _uiState.update { state ->
            state.copy(
                isUpdatingDeviceName = true,
                nameUpdateForm = state.nameUpdateForm.copy(error = null)
            )
        }

        viewModelScope.launch {
            try {
                when (val result = updateDeviceByIdUseCase(
                    id = deviceId,
                    request = UpdateDeviceRequest(name = newName)
                )) {
                    is Resource.Success -> {
                        val updateDevice = result.data
                        _uiState.update { state ->
                            state.copy(
                                devicesState = state.devicesState.mapData { devices ->
                                    devices.map { item ->
                                        if (item.device.id == deviceId) {
                                            item.copy(device = updateDevice)
                                        } else {
                                            item
                                        }
                                    }
                                },
                                showUpdateNameDialog = false,
                                editingDeviceId = null,
                                nameUpdateForm = FormField(value = "")
                            )
                        }

                        trySendUiEvent(
                            IotDashboardUiEvent.ShowSuccessSnackbar(
                                message = UiText.StringResource(R.string.iot_success_edit_device)
                            )
                        )
                    }

                    is Resource.Error -> {
                        _uiState.update { state ->
                            state.copy(
                                nameUpdateForm = state.nameUpdateForm.copy(
                                    error = result.error.asUiText()
                                ),
                            )
                        }

                        trySendUiEvent(
                            IotDashboardUiEvent.ShowErrorSnackbar(
                                message = result.error.asUiText()
                            )
                        )
                    }

                    Resource.Loading -> Unit
                }
            } finally {
                _uiState.update { state ->
                    state.copy(
                        isUpdatingDeviceName = false
                    )
                }
            }
        }
    }

    fun updateDeviceNameFormField(value: String) {
        val result = validateDeviceNameUseCase(value)

        _uiState.update { state ->
            state.copy(
                nameUpdateForm = state.nameUpdateForm.copy(
                    value = value,
                    error = result.errorMessage,
                    isTouched = true
                )
            )
        }
    }

    fun showUpdateNameDialog(device: IotDevice) {
        _uiState.update { state ->
            state.copy(
                showUpdateNameDialog = true,
                editingDeviceId = device.id,
                nameUpdateForm = FormField(
                    value = device.name
                ),
                isUpdatingDeviceName = false
            )
        }
    }

    fun dismissUpdateNameDialog() {
        if (_uiState.value.isUpdatingDeviceName) return

        _uiState.update { state ->
            state.copy(
                showUpdateNameDialog = false,
                editingDeviceId = null,
                nameUpdateForm = FormField("")
            )
        }
    }
}