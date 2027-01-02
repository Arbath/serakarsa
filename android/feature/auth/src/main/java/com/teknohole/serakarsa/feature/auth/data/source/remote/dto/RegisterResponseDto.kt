package com.teknohole.serakarsa.feature.auth.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class RegisterResponseDto(
    @SerializedName("registration_id") val registrationId: String
)
