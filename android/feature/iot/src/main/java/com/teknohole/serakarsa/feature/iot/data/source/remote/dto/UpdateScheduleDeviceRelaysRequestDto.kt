package com.teknohole.serakarsa.feature.iot.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class UpdateScheduleDeviceRelaysRequestDto(
    @SerializedName("name") val name: String?,
    @SerializedName("relay") val relay: List<String>?,
    @SerializedName("status") val status: String?,
    @SerializedName("time") val time: String?,
    @SerializedName("duration") val duration: Int?,
    @SerializedName("repeat") val repeat: List<String>?,
)
