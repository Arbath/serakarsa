package com.teknohole.feature.iot.presentation.device

import com.teknohole.core.common.utils.UiText

sealed interface IotDeviceDetailUiEvent {
    data class ShowErrorSnackbar(
        val message: UiText
    ) : IotDeviceDetailUiEvent

    data class ShowSuccessSnackbar(
        val message: UiText
    ) : IotDeviceDetailUiEvent

    data class ShowWarningSnackbar(
        val message: UiText
    ) : IotDeviceDetailUiEvent

    data class DeviceDeleted(
        val deviceId: String
    ): IotDeviceDetailUiEvent
}