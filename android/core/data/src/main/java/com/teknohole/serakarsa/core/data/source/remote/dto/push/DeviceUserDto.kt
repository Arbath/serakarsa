package com.teknohole.serakarsa.core.data.source.remote.dto.push

import com.google.gson.annotations.SerializedName

data class CreateDeviceUserDto(
    @SerializedName("name") val name: String,
    @SerializedName("fcm_token") val fcmToken: String,
    @SerializedName("platform") val platform: String
)

data class DeviceUserDto(
    @SerializedName("id") val id: String?,
    @SerializedName("user_id") val userId: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("fcm_token") val fcmToken: String?,
    @SerializedName("platform") val platform: String?,
    @SerializedName("updated_at") val updatedAt: String?
)