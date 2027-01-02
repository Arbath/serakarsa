package com.teknohole.serakarsa.feature.auth.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class ResetPasswordRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("new_password") val newPassword: String,
    @SerializedName("verify_password") val verifyPassword: String,
    @SerializedName("otp") val otp: String
)
