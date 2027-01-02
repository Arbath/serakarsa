package com.teknohole.serakarsa.feature.aichat.data.repository

import com.teknohole.serakarsa.core.network.model.BaseResponse

import com.teknohole.serakarsa.feature.aichat.domain.model.Approval
import com.teknohole.serakarsa.feature.aichat.domain.model.ApprovalResult


import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.aichat.data.mapper.toDomain
import com.teknohole.serakarsa.feature.aichat.data.mapper.toDomainList
import com.teknohole.serakarsa.feature.aichat.data.mapper.toDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.source.AiChatRemoteDataSource
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEvent
import com.teknohole.serakarsa.feature.aichat.domain.model.ChatMessage
import com.teknohole.serakarsa.feature.aichat.domain.model.request.AiChatSendRequest
import com.teknohole.serakarsa.feature.aichat.domain.model.response.AiChatSendResponse
import com.teknohole.serakarsa.feature.aichat.domain.repository.AiChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AiChatRepositoryImpl @Inject constructor(
    private val remoteDataSource: AiChatRemoteDataSource
) : AiChatRepository {
    override fun streamAiResponse(
        messageId: String,
        lastEventId: Int?
    ): Flow<Resource<AiStreamEvent, Error>> {
        return remoteDataSource.streamAiResponse(
            messageId, lastEventId
        ).map { result ->
            when (result) {
                is Resource.Success -> Resource.Success(result.data.toDomain())
                is Resource.Error -> Resource.Error(result.error)
                Resource.Loading -> Resource.Loading
            }
        }
    }

    override suspend fun getAiChatHistory(): Resource<List<ChatMessage>, Error> {
        return when (val result = remoteDataSource.getAiChatHistory()) {
            is Resource.Success -> {
                val baseResponse = result.data
                val responseDto = baseResponse.data
                if (baseResponse.success && responseDto != null) {
                    Resource.Success(responseDto.toDomainList())
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal memuat histori chat"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun sendAiChat(
        request: AiChatSendRequest
    ): Resource<AiChatSendResponse, Error> {
        return when (val result =
            remoteDataSource.sendAiChat(request.toDto())) {
            is Resource.Success -> {
                val baseResponse = result.data
                val responseDto = baseResponse.data
                if (baseResponse.success && responseDto != null && !responseDto.messageId.isNullOrBlank()) {
                    Resource.Success(responseDto.toDomain())
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal mengirim pesan ke AI"
                        )
                    )
                }
            }

            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun deleteAiChatHistories(): Resource<Unit, Error> {
        return when (val result = remoteDataSource.deleteAiChatHistories()) {
            is Resource.Success -> {
                val response = result.data
                val confirmation = response.data
                if (response.success && confirmation != null && confirmation.cleared != false) {
                    Resource.Success(Unit)
                } else {
                    Resource.Error(NetworkError.ApiMessage(response.message ?: "Gagal menghapus riwayat chat"))
                }
            }
            is Resource.Error -> Resource.Error(result.error)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun pendingApprovals() =
        remoteDataSource.pendingApprovals().approvalData { response ->
            response.items?.mapNotNull { it.toDomain() }
        }

    override suspend fun resolveApproval(id: String, approved: Boolean) =
        remoteDataSource.resolveApproval(id, approved).approvalData { response ->
            response.toDomain()?.takeIf { it.id == id }
        }

    private fun <T : Any, R : Any> Resource<BaseResponse<T>, NetworkError>.approvalData(
        map: (T) -> R?
    ): Resource<R, Error> = when (this) {
        is Resource.Success -> {
            val value = data.data?.takeIf { data.success }?.let(map)
            if (value != null) Resource.Success(value)
            else Resource.Error(NetworkError.ApiMessage(data.message ?: "Data persetujuan tidak tersedia"))
        }
        is Resource.Error -> Resource.Error(error)
        Resource.Loading -> Resource.Loading
    }
}
