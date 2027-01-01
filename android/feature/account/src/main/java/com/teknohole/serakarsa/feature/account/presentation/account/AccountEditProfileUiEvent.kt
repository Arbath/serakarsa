package com.teknohole.serakarsa.feature.account.presentation.account

import com.teknohole.serakarsa.core.common.utils.UiText

sealed interface AccountEditProfileUiEvent {
    data object Saved : AccountEditProfileUiEvent
    data class ShowMessage(val message: UiText) : AccountEditProfileUiEvent
}
