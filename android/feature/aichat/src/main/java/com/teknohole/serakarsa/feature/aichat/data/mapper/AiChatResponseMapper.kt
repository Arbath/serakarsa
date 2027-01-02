package com.teknohole.serakarsa.feature.aichat.data.mapper

import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatHistoryMessageResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatHistoryResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendResponseDto
import com.teknohole.serakarsa.feature.aichat.domain.model.ChatMessage
import com.teknohole.serakarsa.feature.aichat.domain.model.response.AiChatSendResponse
import java.time.Instant
import java.util.UUID

fun AiChatSendResponseDto.toDomain(): AiChatSendResponse {
    return AiChatSendResponse(
        messageId = messageId
    )
}

fun AiChatHistoryMessageResponseDto.toDomain(): ChatMessage {
    return ChatMessage(
        id = UUID.randomUUID().toString(),
        text = content,
        isUser = role.lowercase() == "user",
        timestamp = try {
            Instant.parse(createdAt).toEpochMilli()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    )
}

fun AiChatHistoryResponseDto.toDomainList(): List<ChatMessage> {
    return messages.map { it.toDomain() }
}