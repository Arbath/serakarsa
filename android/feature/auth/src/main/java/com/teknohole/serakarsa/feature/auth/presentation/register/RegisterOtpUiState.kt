package com.teknohole.serakarsa.feature.auth.presentation.register

import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.common.utils.UiText

data class RegisterOtpUiState(
    val email: String,
    val otp: FormField<String> = FormField(""),

    val isLoading: Boolean = false,
    val isResending: Boolean = false,

    val isVerifySuccess: Boolean = false,
    val isResendSuccess: Boolean = false,

    val errorMessage: UiText? = null,

    val resendTimer: Int = 60,
    val canResend: Boolean = false
)