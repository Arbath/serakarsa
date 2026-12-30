package com.teknohole.feature.iot.presentation.schedule

sealed interface IotRelayScheduleUiEvent {
    data object NavigateBack : IotRelayScheduleUiEvent
}