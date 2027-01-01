package com.teknohole.serakarsa.core.data.source.remote.dto.auth

import com.google.gson.annotations.SerializedName

data class UpdateProfileRequestDto(
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("gender") val gender: String,
    @SerializedName("birthday") val birthday: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone_number") val phoneNumber: String,
    @SerializedName("address") val address: String?
)
