package com.teknohole.serakarsa.feature.account.presentation.account

import com.teknohole.serakarsa.core.common.utils.UiText

sealed interface AccountUiEvent {
    data object LogoutSuccess : AccountUiEvent
    data class ShowMessage(val message: UiText) : AccountUiEvent
}
