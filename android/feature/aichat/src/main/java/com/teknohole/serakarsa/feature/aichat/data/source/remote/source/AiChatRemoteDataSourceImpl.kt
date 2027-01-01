package com.teknohole.serakarsa.feature.aichat.data.source.remote.source

import com.teknohole.serakarsa.core.common.di.IoDispatcher
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.utils.safeApiCall
import com.teknohole.serakarsa.feature.aichat.data.source.remote.api.AiChatApiService
import com.teknohole.serakarsa.feature.aichat.data.source.remote.api.AiChatStreamingApi
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatHistoryResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendRequestDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiStreamEventDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AiChatRemoteDataSourceImpl @Inject constructor(
    private val streamingApi: AiChatStreamingApi,
    private val apiService: AiChatApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : AiChatRemoteDataSource {
    override fun streamAiResponse(
        userId: String,
        messageId: String,
        lastEventId: Int?
    ): Flow<Resource<AiStreamEventDto, NetworkError>> {
        return streamingApi.streamAiResponse(userId, messageId, lastEventId)
    }

    override suspend fun getAiChatHistoryByUserId(userId: String): Resource<BaseResponse<AiChatHistoryResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.getAiChatHistoryByUserId(userId) }
    }

    override suspend fun sendAiChatByUserId(
        userId: String,
        requestDto: AiChatSendRequestDto
    ): Resource<BaseResponse<AiChatSendResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.sendAiChatByUserId(userId, requestDto) }
    }

    override suspend fun deleteAiChatHistoriesByUserId(userId: String): Resource<Unit, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.deleteAiChatHistoriesByUserId(userId) }
    }
}