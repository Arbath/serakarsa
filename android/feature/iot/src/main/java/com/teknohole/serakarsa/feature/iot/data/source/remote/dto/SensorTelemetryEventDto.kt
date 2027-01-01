package com.teknohole.serakarsa.feature.iot.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class SensorTelemetryEventDto(
    @SerializedName("data") val data: Map<String, Double>? = null
)
