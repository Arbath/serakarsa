package com.teknohole.serakarsa.feature.aichat.data.source.remote.dto

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class AiStreamChunkDto(
    @SerializedName("message_id") val messageId: String?,
    @SerializedName("seq") val seq: Int?,
    @SerializedName("type") val type: String?,
    @SerializedName("content") val content: String?,
    @SerializedName("metadata") val metadata: JsonElement?,
    @SerializedName("created_at") val createdAt: String?
)



