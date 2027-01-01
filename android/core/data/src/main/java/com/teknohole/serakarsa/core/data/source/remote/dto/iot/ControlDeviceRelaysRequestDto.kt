package com.teknohole.serakarsa.core.data.source.remote.dto.iot

import com.google.gson.annotations.SerializedName

data class ControlDeviceRelaysRequestDto(
    @SerializedName("relay") val relay: List<String>,
    @SerializedName("status") val status: String
)
