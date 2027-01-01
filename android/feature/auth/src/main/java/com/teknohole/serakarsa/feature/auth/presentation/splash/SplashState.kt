package com.teknohole.serakarsa.feature.auth.presentation.splash

import com.teknohole.serakarsa.core.common.utils.UiText

sealed class SplashState {
    data object Loading : SplashState()
    data object GoToHome : SplashState()
    data class GoToLogin(
        val message: UiText
    ) : SplashState()

    data class Error(
        val message: UiText,
        val isRetrying: Boolean = false
    ) : SplashState()
}