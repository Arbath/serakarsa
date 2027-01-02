package com.teknohole.serakarsa.feature.aichat.domain.model

import com.google.gson.JsonElement

data class AiStreamEvent(
    val messageId: String,
    val type: AiStreamEventType,
    val content: String,
    val metadata: JsonElement?,
    val createdAt: String,
    val sequence: Int? = null,
    val resolution: ApprovalResult? = null
)
