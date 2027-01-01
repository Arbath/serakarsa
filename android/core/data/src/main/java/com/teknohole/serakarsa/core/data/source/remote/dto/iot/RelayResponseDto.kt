package com.teknohole.serakarsa.core.data.source.remote.dto.iot

import com.google.gson.annotations.SerializedName

data class RelayResponseDto(
    @SerializedName("id") val id: String,
    @SerializedName("relay") val relay: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String?,
    @SerializedName("status") val status: String,
    @SerializedName("online_at") val lastOnlineAt: String?,
    @SerializedName("offline_at") val lastOfflineAt: String?,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("device_id") val deviceId: String
)