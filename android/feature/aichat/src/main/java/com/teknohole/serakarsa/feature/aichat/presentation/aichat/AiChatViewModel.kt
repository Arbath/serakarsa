package com.teknohole.serakarsa.feature.aichat.presentation.aichat

import com.teknohole.serakarsa.feature.aichat.domain.repository.AiChatRepository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikepenz.markdown.model.parseMarkdown
import com.teknohole.serakarsa.core.common.di.DefaultDispatcher
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEventType
import com.teknohole.serakarsa.feature.aichat.domain.model.ChatMessage
import com.teknohole.serakarsa.feature.aichat.domain.model.request.AiChatSendRequest
import com.teknohole.serakarsa.feature.aichat.domain.usecase.DeleteAiChatHistoriesUseCase
import com.teknohole.serakarsa.feature.aichat.domain.usecase.GetAiChatHistoryUseCase
import com.teknohole.serakarsa.feature.aichat.domain.usecase.SendAiChatUseCase
import com.teknohole.serakarsa.feature.aichat.domain.usecase.StreamAiResponseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val getAiChatHistoryUseCase: GetAiChatHistoryUseCase,
    private val sendAiChatUseCase: SendAiChatUseCase,
    private val streamAiResponseUseCase: StreamAiResponseUseCase,
    private val deleteAiChatHistoriesUseCase: DeleteAiChatHistoriesUseCase,

    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
    repository: AiChatRepository
) : ViewModel() {

    private val _chatMessages = MutableStateFlow<List<ChatBubbleUiItem>>(emptyList())

    private val _isLoading = MutableStateFlow(true)
    private val _isDeletingHistories = MutableStateFlow(false)
    private val _isSending = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<UiText?>(null)

    private val _inputText = MutableStateFlow(FormField<String>(""))

    //    menyimpan job streaming AI yang sedang berjalan
    private var aiStreamJob: Job? = null
    private var activateStreamMessageId: String? =
        null //menyimpan id pesan ai yang sedang di streaming

    val approvals = ApprovalController(repository, viewModelScope)

    init {
        loadChatHistory()
    }

    val uiState: StateFlow<AiChatUiState> = combine(
        _chatMessages, _isLoading, _isDeletingHistories, _isSending, _errorMessage,
    ) { messages, isLoading, isDeletingHistories, isSending, errorMessage ->
        AiChatUiState(
            chatMessages = messages,
            isLoading = isLoading,
            isDeletingHistories = isDeletingHistories,
            isSending = isSending,
            errorMessage = errorMessage,
        )
    }.combine(_inputText) { state, inputText ->
        state.copy(inputText = inputText)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AiChatUiState()
    )

    private fun loadChatHistory() = viewModelScope.launch {
        _isLoading.value = true

        when (val result = getAiChatHistoryUseCase()) {
            is Resource.Success -> {
                val uiItems = withContext(defaultDispatcher) {
                    result.data.map { domain ->
                        val message = ChatMessage(
                            id = domain.id,
                            text = domain.text,
                            isUser = domain.isUser,
                            timestamp = domain.timestamp
                        )
                        val markdownState = if (!domain.isUser && domain.text.isNotBlank()) {
                            parseMarkdown(domain.text)
                        } else {
                            null
                        }

                        ChatBubbleUiItem(
                            message = message,
                            markdownState = markdownState,

                            uiId = "message:${domain.id}"
                        )
                    }
                }
                _chatMessages.value = uiItems
                _isLoading.value = false
            }

            is Resource.Error -> {
                _errorMessage.value = result.error.asUiText()
                _isLoading.value = false
            }

            Resource.Loading -> Unit
        }
    }

    private fun startListeningStream(messageId: String, lastEventId: Int? = null) {
        aiStreamJob?.cancel()
        activateStreamMessageId = messageId

        aiStreamJob = viewModelScope.launch {
            try {
                streamAiResponseUseCase(
                    messageId = messageId,
                    lastEventId = lastEventId,
                ).collect { result ->
                    when (result) {
                        is Resource.Success -> {
                            val event = result.data
                            val targetId = event.messageId.ifBlank { messageId }
                            if (targetId != messageId) return@collect

                            when (event.type) {
                                AiStreamEventType.APPROVAL_REQUIRED,
                                AiStreamEventType.APPROVAL_RESOLVED -> {
                                    event.resolution?.let(approvals::receive)
                                    approvals.refresh()
                                }
                                AiStreamEventType.CONNECTED -> approvals.refresh()
                                AiStreamEventType.TOOL_CALL, AiStreamEventType.TOOL_RESULT -> {
                                    _chatMessages.update { messages ->
                                        messages.map { item ->
                                            if (item.message.id == targetId) item.copy(
                                                toolActivities = item.toolActivities.applyToolEvent(event)
                                            ) else item
                                        }
                                    }
                                }

                                AiStreamEventType.TOKEN -> {
                                    appendBubbleText(targetId, event.content)
                                }

                                AiStreamEventType.DONE -> {
                                    if (event.content.isNotBlank()) replaceBubbleTextFinal(targetId, event.content)
                                }

                                AiStreamEventType.ERROR -> {
                                    _errorMessage.value = UiText.DynamicString(event.content)
                                }

                                else -> Unit
                            }
                        }

                        is Resource.Error -> {
                            _errorMessage.value = result.error.asUiText()
                            stopActiveAssistantMessages()
                            _isSending.value = false
                        }

                        Resource.Loading -> Unit
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = UiText.DynamicString(
                    e.localizedMessage ?: "Koneksi streaming terputus."
                )


            } finally {
                if (activateStreamMessageId == messageId) {
                    approvals.refresh()
                    activateStreamMessageId = null
                    aiStreamJob = null
                    _isSending.value = false
                    stopActiveAssistantMessages()
                }
            }
        }
    }


    fun sendMessage() {
        val draft = _inputText.value.value
        val text = draft.trim()
        if (_isSending.value || _isLoading.value || _isDeletingHistories.value) return
        if (text.isEmpty() || !AiChatSendRequest.isWithinLimit(text)) return

        _isSending.value = true
        _errorMessage.value = null
        viewModelScope.launch {
            when (val result = sendAiChatUseCase(AiChatSendRequest(text))) {
                is Resource.Success -> {
                    if (_inputText.value.value == draft) onInputTextChange("")
                    val messageId = result.data.messageId
                    appendAcceptedMessage(text, messageId)
                    startListeningStream(messageId)
                }
                is Resource.Error -> {
                    _errorMessage.value = result.error.asUiText()
                    _isSending.value = false
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun appendAcceptedMessage(text: String, messageId: String) {
        val now = System.currentTimeMillis()
        val user = ChatMessage(id = UUID.randomUUID().toString(), text = text, isUser = true, timestamp = now)
        val assistant = ChatMessage(id = messageId, text = "", isUser = false, timestamp = now)
        _chatMessages.update {
            it + ChatBubbleUiItem(user) + ChatBubbleUiItem(assistant, isTyping = true)
        }
    }

    private fun appendBubbleText(messageId: String, chunk: String) {
        _chatMessages.update { list ->
            list.map { bubble ->
                if (bubble.message.id == messageId) {
                    bubble.copy(
                        message = bubble.message.copy(
                            text = bubble.message.text + chunk,
                        ),
                        isTyping = true
                    )
                } else bubble
            }
        }
    }

    private fun replaceBubbleTextFinal(messageId: String, fullText: String) {
        viewModelScope.launch {
            val markdownState = withContext(defaultDispatcher) {
                parseMarkdown(fullText)
            }

            _chatMessages.update { list ->
                list.map { bubble ->
                    if (bubble.message.id == messageId) {
                        bubble.copy(
                            message = bubble.message.copy(
                                text = fullText,
                            ),
                            markdownState = markdownState,
                            isTyping = false
                        )
                    } else bubble
                }
            }
        }
    }

    private fun stopActiveAssistantMessages() {
        _chatMessages.update { list ->
            list.map { bubble ->
                if (!bubble.message.isUser && (bubble.isTyping || bubble.toolActivities.any { it.status == AiToolStatus.Running })) {
                    bubble.copy(
                        isTyping = false,
                        toolActivities = bubble.toolActivities.finishTools()
                    )
                } else {
                    bubble
                }
            }
        }
    }

    fun deleteHistories() = viewModelScope.launch {
        if (_isDeletingHistories.value || _isSending.value || _isLoading.value) return@launch
        _errorMessage.value = null
        _isDeletingHistories.value = true

        when (val result = deleteAiChatHistoriesUseCase()) {
            is Resource.Success -> {
                _errorMessage.value = null
                _chatMessages.update { emptyList() }
                approvals.clearHistory()
            }

            is Resource.Error -> {
                _errorMessage.value = result.error.asUiText()
            }

            Resource.Loading -> Unit
        }
        _isDeletingHistories.value = false
    }

    fun onInputTextChange(value: String) {
        _inputText.update {
            it.copy(value = value, error = null)
        }
    }
}