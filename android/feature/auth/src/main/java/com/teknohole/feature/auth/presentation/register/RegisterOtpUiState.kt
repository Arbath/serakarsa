package com.teknohole.feature.auth.presentation.register

import com.teknohole.core.common.state.FormField
import com.teknohole.core.common.utils.UiText

data class RegisterOtpUiState(
    val email: String = "",
    val otp: FormField<String> = FormField(""),

    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: UiText? = null,

    val resendTimer: Int = 60,
    val canResend: Boolean = false
)