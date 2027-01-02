package com.teknohole.serakarsa.feature.aichat.data.source.remote.source

import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.PendingApprovalsDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.ApprovalResolutionDto

import com.teknohole.serakarsa.core.common.di.IoDispatcher
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.utils.safeApiCall
import com.teknohole.serakarsa.core.network.model.BaseResponse
import com.teknohole.serakarsa.feature.aichat.data.source.remote.api.AiChatApiService
import com.teknohole.serakarsa.feature.aichat.data.source.remote.api.AiChatStreamingApi
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatHistoryClearedDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatHistoryResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendRequestDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiChatSendResponseDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiStreamEventDto
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow

class AiChatRemoteDataSourceImpl @Inject constructor(
    private val streamingApi: AiChatStreamingApi,
    private val apiService: AiChatApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : AiChatRemoteDataSource {
    override fun streamAiResponse(
        messageId: String,
        lastEventId: Int?
    ): Flow<Resource<AiStreamEventDto, NetworkError>> {
        return streamingApi.streamAiResponse(messageId, lastEventId)
    }

    override suspend fun getAiChatHistory(): Resource<BaseResponse<AiChatHistoryResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.getAiChatHistory() }
    }

    override suspend fun sendAiChat(
        requestDto: AiChatSendRequestDto
    ): Resource<BaseResponse<AiChatSendResponseDto>, NetworkError> {
        return safeApiCall(
            dispatcher = ioDispatcher,
            mapHttpError = { status ->
                if (status == 409) {
                    NetworkError.ApiMessage("Sera masih memproses pesan sebelumnya. Coba kirim lagi nanti.")
                } else null
            }
        ) { apiService.sendAiChat(requestDto) }
    }

    override suspend fun deleteAiChatHistories(): Resource<BaseResponse<AiChatHistoryClearedDto>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.deleteAiChatHistories() }
    }

    override suspend fun pendingApprovals():
        Resource<BaseResponse<PendingApprovalsDto>, NetworkError> =
        safeApiCall(ioDispatcher) { apiService.pendingApprovals() }

    override suspend fun resolveApproval(id: String, approved: Boolean):
        Resource<BaseResponse<ApprovalResolutionDto>, NetworkError> =
        safeApiCall(ioDispatcher) { apiService.resolveApproval(id, mapOf("approved" to approved)) }
}
