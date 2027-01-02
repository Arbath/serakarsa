package com.teknohole.serakarsa.feature.auth.domain.model

data class ResetPasswordParam(
    val email: String,
    val newPassword: String,
    val verifyPassword: String,
    val otp: String,
)
