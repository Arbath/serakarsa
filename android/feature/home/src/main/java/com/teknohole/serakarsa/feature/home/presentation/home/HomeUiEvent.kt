package com.teknohole.serakarsa.feature.home.presentation.home

sealed interface HomeUiEvent {
    data class NavigateToDetailIot(
        val deviceId: String
    ) : HomeUiEvent
}