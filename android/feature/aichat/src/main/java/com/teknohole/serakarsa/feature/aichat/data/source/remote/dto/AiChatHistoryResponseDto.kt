package com.teknohole.serakarsa.feature.aichat.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class AiChatHistoryResponseDto(
    @SerializedName("messages") val messages: List<AiChatHistoryMessageResponseDto>
)

data class AiChatHistoryMessageResponseDto(
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: String,
    @SerializedName("created_at") val createdAt: String
)
