package com.teknohole.serakarsa.feature.iot.presentation.schedule

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.usecase.iot.GetDeviceRelaysByDeviceIdUseCase
import com.teknohole.serakarsa.core.navigation.IotScheduleDeviceRelayFormRoute
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.iot.domain.model.IotRelaysSchedule
import com.teknohole.serakarsa.feature.iot.domain.model.request.AddScheduleDeviceRelaysRequest
import com.teknohole.serakarsa.feature.iot.domain.model.request.UpdateScheduleDeviceRelaysRequest
import com.teknohole.serakarsa.feature.iot.domain.usecase.AddScheduleDeviceRelaysByDeviceIdUseCase
import com.teknohole.serakarsa.feature.iot.domain.usecase.GetScheduleDeviceRelaysByIdUseCase
import com.teknohole.serakarsa.feature.iot.domain.usecase.UpdateScheduleDeviceRelaysByDeviceIdUseCase
import com.teknohole.serakarsa.feature.iot.domain.usecase.validation.ValidateScheduleDurationUseCase
import com.teknohole.serakarsa.feature.iot.domain.usecase.validation.ValidateScheduleNameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class IotRelayScheduleFormViewModel @Inject constructor(
    private val getDeviceRelaysByDeviceIdUseCase: GetDeviceRelaysByDeviceIdUseCase,
    private val addScheduleDeviceRelaysByDeviceIdUseCase: AddScheduleDeviceRelaysByDeviceIdUseCase,
    private val getScheduleDeviceRelaysByIdUseCase: GetScheduleDeviceRelaysByIdUseCase,
    private val updateScheduleDeviceRelaysByIdUseCase: UpdateScheduleDeviceRelaysByDeviceIdUseCase,

    private val validateScheduleNameUseCase: ValidateScheduleNameUseCase,
    private val validateScheduleDurationUseCase: ValidateScheduleDurationUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val routeData = savedStateHandle.toRoute<IotScheduleDeviceRelayFormRoute>()

    private val deviceId = routeData.deviceId
    private val scheduleId = routeData.scheduleId

    private val _uiState = MutableStateFlow(IotRelayScheduleFormUiState())
    val uiState: StateFlow<IotRelayScheduleFormUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<IotRelayScheduleUiEvent>(
        capacity = Channel.BUFFERED
    )
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        fetchAvailableRelays()

        if (scheduleId != null) {
            fetchSchedule()
        }
    }


    private fun fetchSchedule() {
        if (scheduleId == null) return
        _uiState.update {
            it.copy(
                isLoadingSchedule = true
            )
        }
        when (val result =
            getScheduleDeviceRelaysByIdUseCase(id = scheduleId, deviceId = deviceId)) {
            is Resource.Success -> {
                updateScheduleFormState(result.data)
            }

            is Resource.Error -> _uiState.update { state ->
                state.copy(
                    errorMessage = result.error.asUiText(),
                    isLoadingSchedule = false
                )
            }

            Resource.Loading -> Unit
        }
    }

    private fun fetchAvailableRelays() = viewModelScope.launch {
        _uiState.update { state ->
            state.copy(
                availableRelays = UiResource.Loading()
            )
        }

        when (val result = getDeviceRelaysByDeviceIdUseCase(forceRefresh = false, id = deviceId)) {
            is Resource.Success -> {
                val relays = result.data
                _uiState.update { state ->
                    state.copy(
                        availableRelays = UiResource.Success(relays)
                    )
                }
            }

            is Resource.Error -> _uiState.update { state ->
                state.copy(
                    availableRelays = UiResource.Error(result.error.asUiText())
                )
            }

            Resource.Loading -> Unit
        }
    }

    private fun updateScheduleFormState(
        schedule: IotRelaysSchedule
    ) {
        _uiState.update { state ->
            state.copy(
                name = state.name.copy(value = schedule.name),
                time = state.time.copy(value = schedule.time),
                duration = state.duration.copy(value = schedule.duration.toString()),
                repeatWeekdays = state.repeatWeekdays.copy(
                    value = schedule.repeatWeekdays?.toSet().orEmpty()
                ),
                selectedRelays = state.selectedRelays.copy(value = schedule.relays.toSet()),
                status = schedule.status,
                isLoadingSchedule = false
            )
        }
    }

    fun updateScheduleName(value: String) {
        val result = validateScheduleNameUseCase(value)

        _uiState.update { state ->
            state.copy(
                name = state.name.copy(
                    value = value,
                    error = result.errorMessage,
                    isTouched = true
                )
            )
        }
    }

    fun updateScheduleTime(value: LocalTime) {
        _uiState.update { state ->
            state.copy(
                time = state.time.copy(
                    value = value,
                    error = null,
                    isTouched = true
                )
            )
        }
    }

    fun updateScheduleDuration(value: String) {
        if (value.isNotEmpty() && value.any { !it.isDigit() }) return
        _uiState.update { state ->
            state.copy(
                duration = state.duration.copy(
                    value = value,
                    error = null,
                    isTouched = true
                )
            )
        }
    }

    fun updateRepeatWeekdays(days: Set<DayOfWeek>) {
        _uiState.update { state ->
            state.copy(
                repeatWeekdays = state.repeatWeekdays.copy(
                    value = days,
                    error = null,
                    isTouched = true
                )
            )
        }
    }

    fun updateScheduleStatus(value: Boolean) {
        _uiState.update { state ->
            state.copy(
                status = value
            )
        }
    }

    fun toggleRelay(relay: String) {
        _uiState.update { state ->
            val currentRelays = state.selectedRelays.value

            val updatedRelays = if (relay in currentRelays) {
                currentRelays - relay
            } else {
                currentRelays + relay
            }

            state.copy(
                selectedRelays = state.selectedRelays.copy(
                    value = updatedRelays,
                    error = null,
                    isTouched = true
                )
            )
        }
    }

    fun submitSchedule() {
        val state = _uiState.value

        val nameResult = validateScheduleNameUseCase(state.name.value)
        val timeError =
            if (state.time.value == null) UiText.DynamicString("Waktu jadwal tidak boleh kosong") else null
        val durationResult = validateScheduleDurationUseCase(duration = state.duration.value)
        val relaysError =
            if (state.selectedRelays.value.isEmpty()) UiText.DynamicString("Relays jadwal tidak boleh kosong") else null

        val hasError = listOf(
            !nameResult.successful,
            timeError != null,
            !durationResult.successful,
            relaysError != null
        ).any { it }

        if (hasError) {
            _uiState.update {
                it.copy(
                    name = it.name.copy(error = nameResult.errorMessage),
                    time = it.time.copy(error = timeError),
                    duration = it.duration.copy(
                        error = durationResult.errorMessage
                    ),
                    selectedRelays = it.selectedRelays.copy(
                        error = relaysError
                    )
                )
            }
            return
        }

        if (scheduleId != null) {
            editSchedule()
        } else {
            addSchedule()
        }


    }

    private fun addSchedule() = viewModelScope.launch {
        val state = _uiState.value

        val selectedTime = state.time.value ?: return@launch


        _uiState.update {
            it.copy(
                isSubmitting = true,
                errorMessage = null,
            )
        }

        val request = AddScheduleDeviceRelaysRequest(
            name = state.name.value,
            relay = state.selectedRelays.value.toList(),
            status = state.status,
            time = selectedTime,
            duration = state.duration.value.toIntOrNull(),
            repeatWeekdays = state.repeatWeekdays.value.toList()
        )

        when (val result = addScheduleDeviceRelaysByDeviceIdUseCase(
            request = request, deviceId = deviceId
        )) {
            is Resource.Success -> {
                _uiState.update {
                    it.copy(
//                        isSubmitting = false,
                        errorMessage = null,
                    )
                }
                _uiEvent.send(IotRelayScheduleUiEvent.NavigateBack)
            }

            is Resource.Error -> {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = result.error.asUiText(),
                    )
                }
            }

            Resource.Loading -> Unit
        }
    }

    private fun editSchedule() = viewModelScope.launch {
        if (scheduleId == null) return@launch
        val state = _uiState.value

        _uiState.update {
            it.copy(
                isSubmitting = true,
                errorMessage = null,
            )
        }

        val request = UpdateScheduleDeviceRelaysRequest(
            name = state.name.value,
            relay = state.selectedRelays.value.toList(),
            status = state.status,
            time = state.time.value,
            duration = state.duration.value.toIntOrNull(),
            repeatWeekdays = state.repeatWeekdays.value.toList(),
        )

        when (val result = updateScheduleDeviceRelaysByIdUseCase(
            request = request, deviceId = deviceId, id = scheduleId
        )) {
            is Resource.Success -> {
                _uiState.update {
                    it.copy(
//                        isSubmitting = false,
                        errorMessage = null,
                    )
                }
                _uiEvent.send(IotRelayScheduleUiEvent.NavigateBack)
            }

            is Resource.Error -> {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = result.error.asUiText(),
                    )
                }
            }

            Resource.Loading -> Unit
        }
    }

    fun onSnackBarShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}