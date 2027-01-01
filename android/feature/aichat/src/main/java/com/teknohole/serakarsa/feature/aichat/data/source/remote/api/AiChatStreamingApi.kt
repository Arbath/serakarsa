package com.teknohole.serakarsa.feature.aichat.data.source.remote.api

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiStreamEventDto
import kotlinx.coroutines.flow.Flow

interface AiChatStreamingApi {
    fun streamAiResponse(
        userId: String,
        messageId: String,
        lastEventId: Int? = null
    ): Flow<Resource<AiStreamEventDto, NetworkError>>


}