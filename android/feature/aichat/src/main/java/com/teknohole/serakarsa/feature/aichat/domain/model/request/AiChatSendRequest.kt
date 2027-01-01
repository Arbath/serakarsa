package com.teknohole.serakarsa.feature.aichat.domain.model.request

data class AiChatSendRequest(
    val message: String
) {
    companion object {
        const val MAX_LENGTH = 4000

        fun isWithinLimit(text: String): Boolean =
            text.codePointCount(0, text.length) <= MAX_LENGTH
    }
}
