package com.teknohole.serakarsa.feature.aichat.data.source.remote.dto

import com.google.gson.annotations.SerializedName

data class AiChatSendRequestDto(
    @SerializedName("message") val message: String,
)
