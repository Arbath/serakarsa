package com.teknohole.feature.aichat.data.source.remote.dto

data class AiStreamEventDto(
    val eventType: String?,
    val chunk: AiStreamChunkDto
)
