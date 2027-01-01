package com.teknohole.serakarsa.feature.home.presentation.home

import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.User

data class HomeUiState(
    val profile: User? = null,
    val errorMessage: UiText? = null,
    val isLoadingCheckIotService: Boolean = false
)
