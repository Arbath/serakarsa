package com.teknohole.serakarsa.feature.aichat.domain.repository

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEvent
import com.teknohole.serakarsa.feature.aichat.domain.model.ChatMessage
import com.teknohole.serakarsa.feature.aichat.domain.model.request.AiChatSendRequest
import com.teknohole.serakarsa.feature.aichat.domain.model.response.AiChatSendResponse
import kotlinx.coroutines.flow.Flow

interface AiChatRepository {
    fun streamAiResponse(
        userId: String,
        messageId: String,
        lastEventId: Int?
    ): Flow<Resource<AiStreamEvent, Error>>

    suspend fun getAiChatHistoryByUserId(
        userId: String
    ): Resource<List<ChatMessage>, Error>

    suspend fun sendAiChatByUserId(
        userId: String,
        request: AiChatSendRequest
    ): Resource<AiChatSendResponse, Error>

    suspend fun deleteAiChatHistoriesByUserId(
        userId: String
    ): Resource<Unit, Error>
}