package com.teknohole.serakarsa.feature.iot.presentation.schedule

sealed interface IotRelayScheduleUiEvent {
    data object NavigateBack : IotRelayScheduleUiEvent
}