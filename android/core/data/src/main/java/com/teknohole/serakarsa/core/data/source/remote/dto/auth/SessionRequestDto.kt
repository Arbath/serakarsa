package com.teknohole.serakarsa.core.data.source.remote.dto.auth

import com.google.gson.annotations.SerializedName

data class SessionRequestDto(
    @SerializedName("refresh_token") val refreshToken: String
)