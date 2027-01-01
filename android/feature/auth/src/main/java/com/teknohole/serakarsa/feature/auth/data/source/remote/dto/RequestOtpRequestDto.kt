package com.teknohole.serakarsa.feature.auth.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class RequestOtpRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("event") val event: String
)
