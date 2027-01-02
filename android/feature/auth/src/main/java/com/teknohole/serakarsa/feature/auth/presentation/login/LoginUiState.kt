package com.teknohole.serakarsa.feature.auth.presentation.login

import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.feature.auth.domain.model.LoginResult

data class LoginUiState(
    val email: FormField<String> = FormField(""),
    val password: FormField<String> = FormField(""),

    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val loginResult: LoginResult? = null,
)
