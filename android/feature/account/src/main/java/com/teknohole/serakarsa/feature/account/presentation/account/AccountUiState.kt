package com.teknohole.serakarsa.feature.account.presentation.account

import com.teknohole.serakarsa.core.domain.model.User

data class AccountUiState(
    val profile: User? = null,

    val isLoading: Boolean = false,
    val isLoggingOut: Boolean = false,

    val isNotificationEnabled: Boolean = true,
    val isCriticalTemperatureNotificationEnabled: Boolean = true,
    val isRelayScheduleNotificationEnabled: Boolean = true,

)