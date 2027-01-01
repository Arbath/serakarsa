package com.teknohole.serakarsa.feature.aichat.data.mapper

import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendRequestDto
import com.teknohole.serakarsa.feature.aichat.domain.model.request.AiChatSendRequest

fun AiChatSendRequest.toDto(): AiChatSendRequestDto {
    return AiChatSendRequestDto(
        message = message
    )
}