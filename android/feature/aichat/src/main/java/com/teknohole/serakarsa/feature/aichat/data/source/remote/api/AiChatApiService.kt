package com.teknohole.serakarsa.feature.aichat.data.source.remote.api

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
}