package com.teknohole.serakarsa.feature.aichat.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class AiChatSendResponseDto(
    @SerializedName("message_id") val messageId: String,
    @SerializedName("status") val status: String
)
