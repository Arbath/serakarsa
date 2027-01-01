package com.teknohole.serakarsa.feature.aichat.data.mapper

import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiStreamEventDto
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEvent
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEventType

fun AiStreamEventDto.toDomain(): AiStreamEvent {
    val safeEventType = sequenceOf(
        eventType, chunk.type
    ).mapNotNull {
        it?.trim()?.takeIf(String::isNotEmpty)
    }.map(AiStreamEventType::fromValue)
        .firstOrNull {
            it != AiStreamEventType.UNKNOWN
        } ?: AiStreamEventType.UNKNOWN

    return AiStreamEvent(
        messageId = chunk.messageId ?: "",
        type = safeEventType,
        content = chunk.content ?: "",
        metadata = chunk.metadata,
        createdAt = chunk.createdAt ?: ""
    )
}