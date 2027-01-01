package com.teknohole.serakarsa.core.network.source.remote

import com.google.gson.annotations.SerializedName

data class RefreshTokenRequestDto(
    @SerializedName("refresh_token") val refreshToken: String
)