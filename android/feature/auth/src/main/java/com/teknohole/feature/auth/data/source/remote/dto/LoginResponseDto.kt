package com.teknohole.feature.auth.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginResponseDto(
//    gunakan @SerializedName agar variable kotlin bisa tetap menggunakan camelCase dari json
//    meskipun JSON dari server menggunakan snake_case
    @SerializedName("access_token")
    val accessToken: String,

    @SerializedName("refresh_token")
    val refreshToken: String,
)
