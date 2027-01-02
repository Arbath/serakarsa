package com.teknohole.serakarsa.feature.iot.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class ScheduleDeviceRelaysResponseDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String?,
    @SerializedName("relay") val relay: List<String>,
    @SerializedName("status") val status: String,
    @SerializedName("time") val time: String,
    @SerializedName("duration") val duration: Int,
    @SerializedName("repeat") val repeat: List<String>,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("device_id") val deviceId: String,
)
