package com.teknohole.serakarsa.feature.aichat.data.source.remote.source

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatHistoryResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendRequestDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiStreamEventDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import kotlinx.coroutines.flow.Flow

interface AiChatRemoteDataSource {
    fun streamAiResponse(
        userId: String,
        messageId: String,
        lastEventId: Int?
    ): Flow<Resource<AiStreamEventDto, NetworkError>>

    suspend fun getAiChatHistoryByUserId(
        userId: String
    ): Resource<BaseResponse<AiChatHistoryResponseDto>, NetworkError>

    suspend fun sendAiChatByUserId(
        userId: String,
        requestDto: AiChatSendRequestDto
    ): Resource<BaseResponse<AiChatSendResponseDto>, NetworkError>

    suspend fun deleteAiChatHistoriesByUserId(
        userId: String
    ): Resource<Unit, NetworkError>
}