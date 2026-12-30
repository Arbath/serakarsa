package com.teknohole.feature.notification.presentation.notification

import com.teknohole.core.common.utils.UiText

sealed interface NotificationUiEvent {
    data class ShowMessage(val message: UiText) : NotificationUiEvent
    data class OpenDeepLink(val screen: String) : NotificationUiEvent
}