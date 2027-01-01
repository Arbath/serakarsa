package com.teknohole.serakarsa.feature.auth.domain.model

data class VerifyOtpParam(
    val email: String,
    val event: OtpEvent,
    val otp: String,
    val registrationId: String? = null
)
