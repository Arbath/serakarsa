package com.teknohole.feature.auth.presentation.login

import com.teknohole.core.common.state.FormField
import com.teknohole.core.common.utils.UiText

data class LoginUiState(
    val email: FormField<String> = FormField(""),
    val password: FormField<String> = FormField(""),

    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val isSuccess: Boolean = false,
)
