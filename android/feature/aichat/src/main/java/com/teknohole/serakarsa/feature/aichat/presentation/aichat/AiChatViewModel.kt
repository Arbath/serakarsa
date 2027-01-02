package com.teknohole.serakarsa.feature.aichat.presentation.aichat

import android.os.SystemClock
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
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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

    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _chatMessages = MutableStateFlow<List<ChatBubbleUiItem>>(emptyList())

    private val _isLoading = MutableStateFlow(true)
    private val _isDeletingHistories = MutableStateFlow(false)
    private val _isSending = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<UiText?>(null)

    private val _inputText = MutableStateFlow(FormField<String>(""))

    private val toolCallStartedAt = mutableMapOf<String, Long>()
    private val toolHideJobs = mutableMapOf<String, Job>()

    //    menyimpan job streaming AI yang sedang berjalan
    private var aiStreamJob: Job? = null
    private var activateStreamMessageId: String? =
        null //menyimpan id pesan ai yang sedang di streaming

    private companion object {
        const val TOOL_CHIP_MIN_VISIBLE_MS = 600L
    }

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
                                AiStreamEventType.TOOL_CALL -> {
                                    showToolLoading(targetId)
                                }

                                AiStreamEventType.TOOL_RESULT -> {
                                    hideToolLoading(targetId)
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

    private fun updateBubbleState(messageId: String, isToolLoading: Boolean) {
        _chatMessages.update { list ->
            list.map { bubble ->
                if (bubble.message.id == messageId) {
                    bubble.copy(isToolLoading = isToolLoading)
                } else bubble
            }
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
        clearToolLoading(messageId)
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
                            isToolLoading = false,
                            isTyping = false
                        )
                    } else bubble
                }
            }
        }
    }

    private fun showToolLoading(messageId: String) {
        toolHideJobs.remove(messageId)?.cancel()
        toolCallStartedAt[messageId] = SystemClock.elapsedRealtime()
        updateBubbleState(
            messageId = messageId,
            isToolLoading = true
        )
    }

    private fun hideToolLoading(messageId: String) {
        val startedAt = toolCallStartedAt[messageId] ?: SystemClock.elapsedRealtime()

        val elapsed = SystemClock.elapsedRealtime() - startedAt
        val remaining = (
                TOOL_CHIP_MIN_VISIBLE_MS - elapsed
                ).coerceAtLeast(0L)

        toolHideJobs.remove(messageId)?.cancel()

        toolHideJobs[messageId] = viewModelScope.launch {
            delay(remaining.milliseconds)
            updateBubbleState(
                messageId = messageId,
                isToolLoading = false
            )
            toolCallStartedAt.remove(messageId)
            toolHideJobs.remove(messageId)
        }
    }

    private fun clearToolLoading(messageId: String) {
        toolHideJobs.remove(messageId)?.cancel()
        toolCallStartedAt.remove(messageId)
        updateBubbleState(messageId = messageId, isToolLoading = false)
    }

    private fun stopActiveAssistantMessages() {
        toolHideJobs.values.forEach { job ->
            job.cancel()
        }
        toolHideJobs.clear()
        toolCallStartedAt.clear()
        _chatMessages.update { list ->
            list.map { bubble ->
                if (!bubble.message.isUser && (bubble.isTyping || bubble.isToolLoading)) {
                    bubble.copy(
                        isTyping = false,
                        isToolLoading = false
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

                toolHideJobs.values.forEach { it.cancel() }
                toolHideJobs.clear()
                toolCallStartedAt.clear()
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