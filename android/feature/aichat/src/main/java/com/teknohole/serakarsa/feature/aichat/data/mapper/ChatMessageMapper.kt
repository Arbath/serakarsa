package com.teknohole.serakarsa.feature.aichat.data.mapper

import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEvent
import com.teknohole.serakarsa.feature.aichat.domain.model.ChatMessage
import java.time.Instant

fun AiStreamEvent.toChatMessage(): ChatMessage {
    return ChatMessage(
        id = messageId,
        text = content,
        isUser = false,
        timestamp = try {
            Instant.parse(createdAt).toEpochMilli()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    )
}