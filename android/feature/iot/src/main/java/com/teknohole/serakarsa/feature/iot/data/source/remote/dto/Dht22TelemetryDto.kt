package com.teknohole.serakarsa.feature.iot.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class Dht22TelemetryDto(
    @SerializedName("temperature") val temperature: Double,
    @SerializedName("humidity") val humidity: Double
)
