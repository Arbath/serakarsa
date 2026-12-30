package com.teknohole.feature.home.presentation.home

sealed interface HomeUiEvent {
    data object NavigateToIotDashboard : HomeUiEvent
    data class NavigateToDetailIot(
        val deviceId: String
    ) : HomeUiEvent
}