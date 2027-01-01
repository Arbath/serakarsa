package com.teknohole.serakarsa.feature.iot.presentation.dashboard

import com.teknohole.serakarsa.core.common.utils.UiText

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