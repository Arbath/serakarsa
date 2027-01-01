package com.teknohole.serakarsa.feature.aichat.domain.usecase

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEvent
import com.teknohole.serakarsa.feature.aichat.domain.repository.AiChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StreamAiResponseUseCase @Inject constructor(
    private val repository: AiChatRepository
) {
    operator fun invoke(
        userId: String,
        messageId: String,
        lastEventId: Int? = null
    ): Flow<Resource<AiStreamEvent, Error>> {
        return repository.streamAiResponse(userId, messageId, lastEventId)
    }
}