package com.teknohole.serakarsa.feature.aichat.domain.usecase

import com.teknohole.serakarsa.feature.aichat.domain.repository.AiChatRepository
import javax.inject.Inject

class GetAiChatHistoryByUserId @Inject constructor(
    private val repository: AiChatRepository
) {
    suspend operator fun invoke(userId: String) = repository.getAiChatHistoryByUserId(userId)
}