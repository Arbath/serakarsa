package com.teknohole.serakarsa.feature.aichat.data.source.remote.api

import retrofit2.http.Path

import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.PendingApprovalsDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.ApprovalResolutionDto

import com.teknohole.serakarsa.core.network.model.BaseResponse
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatHistoryClearedDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatHistoryResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendRequestDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST

interface AiChatApiService {
    @GET("agent/chat/history")
    suspend fun getAiChatHistory(): Response<BaseResponse<AiChatHistoryResponseDto>>

    @POST("agent/chat")
    suspend fun sendAiChat(
        @Body requestDto: AiChatSendRequestDto
    ): Response<BaseResponse<AiChatSendResponseDto>>

    @DELETE("agent/chat")
    suspend fun deleteAiChatHistories(): Response<BaseResponse<AiChatHistoryClearedDto>>

    @GET("agent/chat/approvals")
    suspend fun pendingApprovals(): Response<BaseResponse<PendingApprovalsDto>>

    @POST("agent/chat/approval/{id}")
    suspend fun resolveApproval(
        @Path("id") id: String,
        @Body decision: Map<String, Boolean>
    ): Response<BaseResponse<ApprovalResolutionDto>>
}
