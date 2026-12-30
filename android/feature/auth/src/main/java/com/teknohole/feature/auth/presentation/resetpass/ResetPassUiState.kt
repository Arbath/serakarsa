package com.teknohole.feature.auth.presentation.resetpass

import com.teknohole.core.common.state.FormField
import com.teknohole.core.common.utils.UiText

data class ResetPassUiState(
    val email: FormField<String> = FormField(""),
    val otp: FormField<String> = FormField(""),
    val password: FormField<String> = FormField(""),
    val verifyPassword: FormField<String> = FormField(""),

    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: UiText? = null,

    val resendTimer: Int = 60,
    val canResend: Boolean = false
)