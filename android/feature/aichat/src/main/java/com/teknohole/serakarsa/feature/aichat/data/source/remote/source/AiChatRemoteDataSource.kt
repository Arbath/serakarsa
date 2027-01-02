package com.teknohole.serakarsa.feature.aichat.data.source.remote.source

import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.PendingApprovalsDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.ApprovalResolutionDto

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.network.model.BaseResponse
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatHistoryClearedDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatHistoryResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendRequestDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiStreamEventDto
import kotlinx.coroutines.flow.Flow

interface AiChatRemoteDataSource {
    fun streamAiResponse(
        messageId: String,
        lastEventId: Int?
    ): Flow<Resource<AiStreamEventDto, NetworkError>>

    suspend fun getAiChatHistory(): Resource<BaseResponse<AiChatHistoryResponseDto>, NetworkError>

    suspend fun sendAiChat(
        requestDto: AiChatSendRequestDto
    ): Resource<BaseResponse<AiChatSendResponseDto>, NetworkError>

    suspend fun deleteAiChatHistories(): Resource<BaseResponse<AiChatHistoryClearedDto>, NetworkError>

    suspend fun pendingApprovals():
        Resource<BaseResponse<PendingApprovalsDto>, NetworkError>

    suspend fun resolveApproval(id: String, approved: Boolean):
        Resource<BaseResponse<ApprovalResolutionDto>, NetworkError>
}
