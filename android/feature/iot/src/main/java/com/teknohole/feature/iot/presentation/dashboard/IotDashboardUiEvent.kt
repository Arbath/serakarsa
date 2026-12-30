package com.teknohole.feature.iot.presentation.dashboard

import com.teknohole.core.common.utils.UiText

sealed interface IotDashboardUiEvent {
    data class ShowErrorSnackbar(
        val message: UiText
    ) : IotDashboardUiEvent

    data class ShowSuccessSnackbar(
        val message: UiText
    ) : IotDashboardUiEvent

    data class ShowWarningSnackbar(
        val message: UiText
    ) : IotDashboardUiEvent
}