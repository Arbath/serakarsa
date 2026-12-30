package com.teknohole.feature.aichat.data.mapper

import com.teknohole.feature.aichat.data.source.remote.dto.AiChatSendRequestDto
import com.teknohole.feature.aichat.domain.model.request.AiChatSendRequest

fun AiChatSendRequest.toDto(): AiChatSendRequestDto {
    return AiChatSendRequestDto(
        message = message
    )
}