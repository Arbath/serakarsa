package com.teknohole.serakarsa.feature.aichat.data.source.remote.api

import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatHistoryResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendRequestDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendResponseDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AiChatApiService {
    @GET("agent/chat/{userId}/history")
    suspend fun getAiChatHistoryByUserId(
        @Path("userId") userId: String
    ): Response<BaseResponse<AiChatHistoryResponseDto>>

    @POST("agent/chat/{userId}")
    suspend fun sendAiChatByUserId(
        @Path("userId") userId: String,
        @Body requestDto: AiChatSendRequestDto
    ): Response<BaseResponse<AiChatSendResponseDto>>

    @DELETE("agent/chat/{userId}")
    suspend fun deleteAiChatHistoriesByUserId(
        @Path("userId") userId: String
    ): Response<Unit>
}