package com.teknohole.core.data.source.remote.dto.iot

import com.google.gson.annotations.SerializedName

data class IotServiceActivationResponseDto(
    @SerializedName("status") val status: String
)