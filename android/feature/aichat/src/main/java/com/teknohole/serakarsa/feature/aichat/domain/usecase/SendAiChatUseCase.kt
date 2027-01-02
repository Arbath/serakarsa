package com.teknohole.serakarsa.feature.aichat.domain.usecase

import com.teknohole.serakarsa.feature.aichat.domain.model.request.AiChatSendRequest
import com.teknohole.serakarsa.feature.aichat.domain.repository.AiChatRepository
import javax.inject.Inject

class SendAiChatUseCase @Inject constructor(
    private val repository: AiChatRepository
) {
    suspend operator fun invoke(request: AiChatSendRequest) =
        repository.sendAiChat(request)
}