package com.teknohole.serakarsa.feature.auth.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginResponseDto(
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("refresh_token") val refreshToken: String?,
    @SerializedName("user") val user: LoginUserDto?
)

data class LoginUserDto(
    @SerializedName("registration_id") val registrationId: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("status") val status: String?
)
