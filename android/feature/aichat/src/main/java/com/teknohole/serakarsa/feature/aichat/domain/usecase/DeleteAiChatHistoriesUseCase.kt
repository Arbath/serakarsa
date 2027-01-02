package com.teknohole.serakarsa.feature.aichat.domain.usecase

import com.teknohole.serakarsa.feature.aichat.domain.repository.AiChatRepository
import javax.inject.Inject

class DeleteAiChatHistoriesUseCase @Inject constructor(
    private val repository: AiChatRepository
) {
    suspend operator fun invoke() = repository.deleteAiChatHistories()
}