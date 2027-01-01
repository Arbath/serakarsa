package com.teknohole.serakarsa.core.data.source.remote.dto.push

import com.google.gson.annotations.SerializedName

data class NotificationDto(
    @SerializedName("id") val id: String?,
    @SerializedName("user_id") val userId: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("body") val body: String?,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("data") val data: Map<String, String>?,
    @SerializedName("is_read") val isRead: Boolean?,
    @SerializedName("created_at") val createdAt: String?
)