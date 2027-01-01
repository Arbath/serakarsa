package com.teknohole.serakarsa.feature.auth.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class VerifyOtpRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("event") val event: String,
    @SerializedName("otp") val otp: String,
    @SerializedName("registration_id") val registrationId: String?
)
