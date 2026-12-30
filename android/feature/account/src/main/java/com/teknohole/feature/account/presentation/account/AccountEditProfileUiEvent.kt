package com.teknohole.feature.account.presentation.account

import com.teknohole.core.common.utils.UiText

sealed interface AccountEditProfileUiEvent {
    data object Saved : AccountEditProfileUiEvent
    data class ShowMessage(val message: UiText) : AccountEditProfileUiEvent
}
