package com.teknohole.serakarsa.core.data.source.remote.dto.iot

import com.google.gson.annotations.SerializedName

data class DeviceResponseDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("serial") val serial: String,
    @SerializedName("model") val model: String,
    @SerializedName("feature") val feature: List<String>,
    @SerializedName("created_at") val createdAt: String
)
