package com.teknohole.serakarsa.feature.account.presentation.account

import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.User
import com.teknohole.serakarsa.core.domain.repository.UserDevice

data class AccountUiState(
    val profile: User? = null,

    val isLoading: Boolean = false,
    val isLoggingOut: Boolean = false,

    val isNotificationEnabled: Boolean = true,
    val isCriticalTemperatureNotificationEnabled: Boolean = true,
    val isRelayScheduleNotificationEnabled: Boolean = true,

    val devices: List<UserDevice> = emptyList(),
    val isLoadingDevices: Boolean = false,
    val devicesErrorMessage: UiText? = null,
    val deletingDeviceId: String? = null,
)