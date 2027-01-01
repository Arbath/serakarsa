package com.teknohole.serakarsa.core.network.source.remote

import com.google.gson.annotations.SerializedName

data class RefreshTokenResponseDto(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)

