package com.teknohole.serakarsa.feature.aichat.presentation.aichat

import com.mikepenz.markdown.model.State as MarkdownParseState
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.feature.aichat.domain.model.ChatMessage

data class AiChatUiState(
    val inputText: FormField<String> = FormField(""),
    val isLoading: Boolean = true,
    val isDeletingHistories: Boolean = false,
    val isSending: Boolean = false,
    val errorMessage: UiText? = null,
    val chatMessages: List<ChatBubbleUiItem> = emptyList(),
)

data class ChatBubbleUiItem(
    val message: ChatMessage,
    val isTyping: Boolean = false,
    val toolActivities: List<AiToolActivity> = emptyList(),

    val markdownState: MarkdownParseState? = null, //hasil parsing markdown yang sudah disiapkan di viewmodel
    val uiId: String = "message:${message.id}"
)