package com.teknohole.serakarsa.core.data.source.remote.dto.iot

import com.google.gson.annotations.SerializedName

data class DeviceSensorResponseDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("model") val model: String,
    @SerializedName("data") val sensorData: Map<String, Double>?,
    @SerializedName("device_id") val deviceId: String
)
