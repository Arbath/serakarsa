package com.teknohole.serakarsa.feature.iot.presentation.device

import com.teknohole.serakarsa.core.domain.repository.GlobalIotManagerRepository

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.common.utils.dataOrNull
import com.teknohole.serakarsa.core.common.utils.mapData
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensor
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData
import com.teknohole.serakarsa.core.domain.model.iot.IotSensorModel
import com.teknohole.serakarsa.core.domain.model.iot.request.ControlDeviceRelaysRequest
import com.teknohole.serakarsa.core.domain.model.iot.request.UpdateDeviceSensorRequest
import com.teknohole.serakarsa.core.domain.usecase.iot.ControlDeviceRelaysByDeviceId
import com.teknohole.serakarsa.core.domain.usecase.iot.DeleteDeviceByIdUseCase
import com.teknohole.serakarsa.core.domain.usecase.iot.GetDetailDeviceUseCase
import com.teknohole.serakarsa.core.domain.usecase.iot.GetDeviceRelaysByDeviceIdUseCase
import com.teknohole.serakarsa.core.domain.usecase.iot.GetDeviceSensorsUseCase
import com.teknohole.serakarsa.core.domain.usecase.iot.UpdateDeviceSensorByIdUseCase
import com.teknohole.serakarsa.core.navigation.IotDeviceRoute
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.iot.R
import com.teknohole.serakarsa.feature.iot.domain.usecase.DeleteScheduleDeviceRelaysByDeviceIdUseCase
import com.teknohole.serakarsa.feature.iot.domain.usecase.GetScheduleDeviceRelaysByDeviceIdUseCase
import com.teknohole.serakarsa.feature.iot.domain.usecase.StreamDeviceSensorUseCase
import com.teknohole.serakarsa.feature.iot.domain.usecase.validation.ValidateSensorNameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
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
class IotDeviceDetailViewModel @Inject constructor(
    private val relayRepository: GlobalIotManagerRepository,
    private val getDetailDeviceUseCase: GetDetailDeviceUseCase,
    private val deleteDeviceByIdUseCase: DeleteDeviceByIdUseCase,
    private val getDeviceSensorsUseCase: GetDeviceSensorsUseCase,
    private val updateDeviceSensorByIdUseCase: UpdateDeviceSensorByIdUseCase,
    private val getDeviceRelaysByDeviceIdUseCase: GetDeviceRelaysByDeviceIdUseCase,
    private val controlDeviceRelaysByDeviceId: ControlDeviceRelaysByDeviceId,
    private val getScheduleDeviceRelaysByDeviceIdUseCase: GetScheduleDeviceRelaysByDeviceIdUseCase,
    private val deleteScheduleDeviceRelayByIdUseCase: DeleteScheduleDeviceRelaysByDeviceIdUseCase,
    private val streamDeviceSensorUseCase: StreamDeviceSensorUseCase,

    private val validateSensorNameUseCase: ValidateSensorNameUseCase,

    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val routeData = savedStateHandle.toRoute<IotDeviceRoute>()
    val deviceId = routeData.id
    val relayEditor = RelayEditor(deviceId, relayRepository, viewModelScope) { saved ->
        _uiState.update { state ->
            state.copy(relaysState = state.relaysState.mapData { items ->
                items.map { item ->
                    if (item.id != saved.id) item
                    else item.copy(name = saved.name, description = saved.description)
                }
            })
        }
    }

    private val _uiState = MutableStateFlow(IotDeviceDetailUiState())
    val uiState: StateFlow<IotDeviceDetailUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<IotDeviceDetailUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    private fun trySendUiEvent(event: IotDeviceDetailUiEvent) {
        val result = _uiEvent.trySend(event)

        if (result.isFailure) {
            Log.w("IotDashboardViewModel", "failed to send UI event: $event")
        }
    }

    private data class SensorStreamHandle(
        val model: IotSensorModel,
        val job: Job
    )

    private val sensorStreamJobs = mutableMapOf<String, SensorStreamHandle>()

    init {
        fetchIotDevice()
        fetchDeviceSensors()
        fetchDeviceRelays()
        fetchRelaysSchedules()
    }

    fun fetchIotDevice(
        forceRefresh: Boolean = false
    ) = viewModelScope.launch {
        _uiState.update { state ->
            state.copy(
                deviceState = UiResource.Loading(
                    previousData = state.deviceState.dataOrNull()
                )
            )
        }

        when (val deviceResult =
            getDetailDeviceUseCase(forceRefresh = forceRefresh, id = deviceId)) {
            is Resource.Success -> {
                _uiState.update { state ->
                    state.copy(
                        deviceState = UiResource.Success(
                            deviceResult.data
                        )
                    )
                }
            }

            is Resource.Error -> {
                _uiState.update { state ->
                    state.copy(
                        deviceState = UiResource.Error(
                            message = deviceResult.error.asUiText(),
                            previousData = state.deviceState.dataOrNull()
                        )
                    )
                }
            }

            Resource.Loading -> Unit
        }
    }

    fun refreshDevice() {
        val state = _uiState.value
        if (state.deviceState is UiResource.Loading || state.sensorsState is UiResource.Loading ||
            state.relaysState is UiResource.Loading
        ) return

        fetchIotDevice(forceRefresh = true)
        fetchDeviceSensors(forceRefresh = true)
        fetchDeviceRelays(forceRefresh = true)
    }

    private fun fetchDeviceSensors(forceRefresh: Boolean = false) = viewModelScope.launch {
        _uiState.update { state ->
            state.copy(
                sensorsState = UiResource.Loading(
                    previousData = state.sensorsState.dataOrNull()
                )
            )
        }

        when (val result = getDeviceSensorsUseCase(forceRefresh = forceRefresh, id = deviceId)) {
            is Resource.Success -> {
                val prevSensors = _uiState.value.sensorsState
                    .dataOrNull()
                    .orEmpty()
                    .associateBy { it.id }

                val sensors = result.data.map { sensor ->
                    val prevSensor = prevSensors[sensor.id]

                    sensor.copy(
                        data = prevSensor?.data ?: sensor.data
                    )
                }

                _uiState.update { state ->
                    state.copy(
                        sensorsState = UiResource.Success(
                            sensors
                        )
                    )
                }
                startSensorStreams(sensors)
            }

            is Resource.Error -> {
                _uiState.update { state ->
                    state.copy(
                        sensorsState = UiResource.Error(
                            message = result.error.asUiText(),
                            previousData = state.sensorsState.dataOrNull()
                        )
                    )
                }

            }

            Resource.Loading -> Unit
        }
    }

    private fun startSensorStreams(
        sensors: List<IotDeviceSensor>
    ) {
        val activeSensorIds = sensors.map { it.id }.toSet()

//        batalkan koneksi sensor yang sudah tidak ada di daftar terbaru
        sensorStreamJobs.keys.toList().forEach { sensorId ->
            if (sensorId !in activeSensorIds) {
                sensorStreamJobs.remove(sensorId)?.job?.cancel()
            }
        }

        sensors.forEach { sensor ->
            val existingStream = sensorStreamJobs[sensor.id]
            if (existingStream != null && existingStream.model == sensor.model && existingStream.job.isActive) {
                return@forEach //jangan membuat koneksi baru
            }

//            batalkan koneksi lama apabila model sensor berubah
//            atau job sebelumnya sudah tidak aktif.
            existingStream?.job?.cancel()

            val job = viewModelScope.launch {
                streamDeviceSensorUseCase(
                    deviceId = deviceId,
                    sensorId = sensor.id,
                    sensorModel = sensor.model
                ).collect { result ->
                    when (result) {
                        is Resource.Success -> {
                            updateSensorData(
                                sensorId = sensor.id,
                                data = result.data
                            )
//                            hapus error stream jika koneksi berhasil
                            _uiState.update { state ->
                                state.copy(
                                    sensorStreamErrors = state.sensorStreamErrors - sensor.id
                                )
                            }
                        }

                        is Resource.Error -> {
                            _uiState.update { state ->
                                state.copy(
                                    sensorStreamErrors = state.sensorStreamErrors + (sensor.id to result.error.asUiText())
                                )
                            }

                        }

                        Resource.Loading -> Unit
                    }
                }
            }
            sensorStreamJobs[sensor.id] = SensorStreamHandle(model = sensor.model, job = job)
        }
    }

    private fun updateSensorData(
        sensorId: String,
        data: IotDeviceSensorData
    ) {
        _uiState.update { state ->
            state.copy(
                sensorsState = state.sensorsState.mapData { sensors ->
                    sensors.map { sensor ->
                        if (sensor.id == sensorId) {
                            sensor.copy(data = data)
                        } else {
                            sensor
                        }
                    }
                }
            )
        }
    }

    fun fetchDeviceRelays(
        forceRefresh: Boolean = false
    ) = viewModelScope.launch {
        _uiState.update { state ->
            state.copy(
                relaysState = UiResource.Loading(
                    previousData = state.relaysState.dataOrNull()
                )
            )
        }

        when (val result =
            getDeviceRelaysByDeviceIdUseCase(forceRefresh = forceRefresh, id = deviceId)) {
            is Resource.Success -> {
                _uiState.update { state ->
                    state.copy(
                        relaysState = UiResource.Success(
                            result.data
                        )
                    )
                }
            }

            is Resource.Error -> {
                _uiState.update { state ->
                    state.copy(
                        relaysState = UiResource.Error(
                            message = result.error.asUiText(),
                            previousData = state.relaysState.dataOrNull()
                        )
                    )
                }
            }

            Resource.Loading -> Unit
        }
    }

    fun fetchRelaysSchedules(
        forceRefresh: Boolean = false
    ) = viewModelScope.launch {
        _uiState.update { state ->
            state.copy(
                schedulesState = UiResource.Loading(
                    previousData = state.schedulesState.dataOrNull()
                )
            )
        }

        when (val result =
            getScheduleDeviceRelaysByDeviceIdUseCase(forceRefresh = forceRefresh, id = deviceId)) {
            is Resource.Success -> {
                _uiState.update { state ->
                    state.copy(
                        schedulesState = UiResource.Success(
                            result.data
                        )
                    )
                }
            }

            is Resource.Error -> {
                _uiState.update { state ->
                    state.copy(
                        schedulesState = UiResource.Error(
                            message = result.error.asUiText(),
                            previousData = state.schedulesState.dataOrNull()
                        )
                    )
                }
            }

            Resource.Loading -> Unit
        }
    }

    fun controlRelayStatus(relay: String, status: Boolean) {
        if (relay in _uiState.value.updatingRelays) return
        _uiState.update { state ->
            state.copy(
                updatingRelays = state.updatingRelays + relay,
                relayActionErrors = state.relayActionErrors - relay
            )
        }

        val request = ControlDeviceRelaysRequest(relay = listOf(relay), status = status)
        viewModelScope.launch {
            try {
                when (val result =
                    controlDeviceRelaysByDeviceId(id = deviceId, request = request)) {
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                relaysState = it.relaysState.mapData { relays ->
                                    relays.map { relayItem ->
                                        if (relayItem.relay == relay) {
                                            relayItem.copy(status = status)
                                        } else {
                                            relayItem
                                        }
                                    }
                                }
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiState.update { state ->
                            state.copy(
                                relayActionErrors = state.relayActionErrors + (relay to result.error.asUiText())
                            )
                        }
                        _uiEvent.send(
                            IotDeviceDetailUiEvent.ShowErrorSnackbar(
                                message = result.error.asUiText()
                            )
                        )
                    }

                    Resource.Loading -> Unit
                }
            } finally {
                _uiState.update { state ->
                    state.copy(
                        updatingRelays = state.updatingRelays - relay
                    )
                }
            }
        }
    }

    fun submitDeleteSchedule() {
        val currentState = _uiState.value

        if (currentState.isDeletingItem) return
        val scheduleId = currentState.deleteTargetScheduleId

        if (scheduleId == null) {
            trySendUiEvent(
                IotDeviceDetailUiEvent.ShowErrorSnackbar(
                    message = UiText.StringResource(R.string.iot_error_delete_schedule_id_empty)
                )
            )
            return
        }

        _uiState.update { state ->
            state.copy(
                isDeletingItem = true,
            )
        }

        viewModelScope.launch {
            try {
                when (val result = deleteScheduleDeviceRelayByIdUseCase(deviceId, scheduleId)) {
                    is Resource.Success -> {
                        _uiState.update { state ->
                            state.copy(
                                schedulesState = state.schedulesState.mapData { schedules ->
                                    schedules.filter { it.id != scheduleId }
                                },
                                deleteTargetScheduleId = null,
                                showDeleteScheduleDialog = false,
                            )
                        }

                        trySendUiEvent(
                            IotDeviceDetailUiEvent.ShowSuccessSnackbar(
                                message = UiText.StringResource(R.string.iot_success_delete_schedule)
                            )
                        )
                    }

                    is Resource.Error -> {
                        trySendUiEvent(
                            IotDeviceDetailUiEvent.ShowErrorSnackbar(
                                message = result.error.asUiText()
                            )
                        )
                    }

                    Resource.Loading -> Unit
                }
            } finally {
                _uiState.update { state ->
                    state.copy(
                        isDeletingItem = false
                    )
                }
            }
        }
    }

    fun submitDeleteDevice() {

        if (_uiState.value.isDeletingItem) return

        _uiState.update { state ->
            state.copy(
                isDeletingItem = true,
            )
        }

        viewModelScope.launch {
            try {
                when (val result = deleteDeviceByIdUseCase(deviceId)) {
                    is Resource.Success -> {
                        _uiState.update { state ->
                            state.copy(
                                showDeleteScheduleDialog = false,
                            )
                        }

                        trySendUiEvent(
                            IotDeviceDetailUiEvent.DeviceDeleted(
                                deviceId = deviceId
                            )
                        )
                    }

                    is Resource.Error -> {
                        trySendUiEvent(
                            IotDeviceDetailUiEvent.ShowErrorSnackbar(
                                message = result.error.asUiText()
                            )
                        )
                    }

                    Resource.Loading -> Unit
                }
            } finally {
                _uiState.update { state ->
                    state.copy(
                        isDeletingItem = false
                    )
                }
            }
        }
    }

    fun submitEditSensor() {
        val currentState = _uiState.value

        if (currentState.isUpdatingItem) return
        val sensorId = currentState.editingSensorId

        if (sensorId == null) {
            trySendUiEvent(
                IotDeviceDetailUiEvent.ShowErrorSnackbar(
                    message = UiText.StringResource(R.string.iot_error_update_sensor_empty_id)
                )
            )
            return
        }

        val newName = currentState.sensorUpdateForm.value.trim()

        val validationResult = validateSensorNameUseCase(newName)
        if (!validationResult.successful) {
            _uiState.update { state ->
                state.copy(
                    sensorUpdateForm = state.sensorUpdateForm.copy(
                        error = validationResult.errorMessage,
                        isTouched = true
                    )
                )
            }

            trySendUiEvent(
                IotDeviceDetailUiEvent.ShowWarningSnackbar(
                    message = validationResult.errorMessage
                        ?: UiText.StringResource(CoreR.string.core_error_invalid_form)
                )
            )
            return
        }

        _uiState.update { state ->
            state.copy(
                isUpdatingItem = true,
                sensorUpdateForm = state.sensorUpdateForm.copy(error = null)
            )
        }

        viewModelScope.launch {
            try {
                when (val result = updateDeviceSensorByIdUseCase(
                    id = deviceId,
                    sensorId = sensorId,
                    request = UpdateDeviceSensorRequest(name = newName)
                )) {
                    is Resource.Success -> {
                        val updatedSensor = result.data
                        _uiState.update { state ->
                            state.copy(
                                sensorsState = state.sensorsState.mapData { sensors ->
                                    sensors.map { item ->
                                        if (item.id == sensorId) {
                                            updatedSensor
                                        } else {
                                            item
                                        }
                                    }
                                },
                                showEditSensorDialog = false,
                                editingSensorId = null,
                                sensorUpdateForm = FormField(value = "")
                            )
                        }

                        trySendUiEvent(
                            IotDeviceDetailUiEvent.ShowSuccessSnackbar(
                                message = UiText.StringResource(R.string.iot_success_edit_sensor)
                            )
                        )
                    }

                    is Resource.Error -> {
                        _uiState.update { state ->
                            state.copy(
                                sensorUpdateForm = state.sensorUpdateForm.copy(
                                    error = result.error.asUiText()
                                )
                            )
                        }

                        trySendUiEvent(
                            IotDeviceDetailUiEvent.ShowErrorSnackbar(
                                message = result.error.asUiText()
                            )
                        )
                    }

                    Resource.Loading -> Unit
                }
            } finally {
                _uiState.update { state ->
                    state.copy(
                        isUpdatingItem = false
                    )
                }
            }
        }
    }

    fun updateSensorNameFormField(value: String) {
        val result = validateSensorNameUseCase(value)

        _uiState.update { state ->
            state.copy(
                sensorUpdateForm = state.sensorUpdateForm.copy(
                    value = value,
                    error = result.errorMessage,
                    isTouched = true
                )
            )
        }
    }

    fun showDeleteScheduleDialog(scheduleId: String) {
        _uiState.update { state ->
            state.copy(
                showDeleteScheduleDialog = true,
                deleteTargetScheduleId = scheduleId,
                isDeletingItem = false
            )
        }
    }

    fun showDeleteDeviceDialog() {
        _uiState.update {
            it.copy(
                showDeleteDeviceDialog = true,
                isDeletingItem = false
            )
        }
    }

    fun showEditSensorDialog(sensorId: String, sensorName: String) {
        _uiState.update { state ->
            state.copy(
                showEditSensorDialog = true,
                editingSensorId = sensorId,
                sensorUpdateForm = FormField(
                    value = sensorName
                ),
                isUpdatingItem = false
            )
        }
    }

    fun dismissDeleteScheduleDialog() {
        if (_uiState.value.isDeletingItem) return

        _uiState.update { state ->
            state.copy(
                showDeleteScheduleDialog = false,
                deleteTargetScheduleId = null,
            )
        }
    }

    fun dismissDeleteDeviceDialog() {
        if (_uiState.value.isDeletingItem) return

        _uiState.update {
            it.copy(
                showDeleteDeviceDialog = false,
            )
        }
    }

    fun dismissEditSensorDialog() {
        if (_uiState.value.isUpdatingItem) return

        _uiState.update { state ->
            state.copy(
                showEditSensorDialog = false,
                editingSensorId = null,
                sensorUpdateForm = FormField("")
            )
        }
    }
}