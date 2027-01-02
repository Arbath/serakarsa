package com.teknohole.serakarsa.feature.aichat.domain.repository

import com.teknohole.serakarsa.feature.aichat.domain.model.Approval
import com.teknohole.serakarsa.feature.aichat.domain.model.ApprovalResult

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEvent
import com.teknohole.serakarsa.feature.aichat.domain.model.ChatMessage
import com.teknohole.serakarsa.feature.aichat.domain.model.request.AiChatSendRequest
import com.teknohole.serakarsa.feature.aichat.domain.model.response.AiChatSendResponse
import kotlinx.coroutines.flow.Flow

interface AiChatRepository {
    fun streamAiResponse(
        messageId: String,
        lastEventId: Int?
    ): Flow<Resource<AiStreamEvent, Error>>

    suspend fun getAiChatHistory(): Resource<List<ChatMessage>, Error>

    suspend fun sendAiChat(
        request: AiChatSendRequest
    ): Resource<AiChatSendResponse, Error>

    suspend fun deleteAiChatHistories(): Resource<Unit, Error>

    suspend fun pendingApprovals(): Resource<List<Approval>, Error>
    suspend fun resolveApproval(id: String, approved: Boolean): Resource<ApprovalResult, Error>
}
