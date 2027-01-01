package com.teknohole.serakarsa.feature.aichat.presentation.aichat

import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.mikepenz.markdown.model.parseMarkdown
import com.teknohole.serakarsa.core.common.di.DefaultDispatcher
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.navigation.AiChatRoute
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEventType
import com.teknohole.serakarsa.feature.aichat.domain.model.ChatMessage
import com.teknohole.serakarsa.feature.aichat.domain.model.request.AiChatSendRequest
import com.teknohole.serakarsa.feature.aichat.domain.usecase.DeleteAiChatHistoriesByUserId
import com.teknohole.serakarsa.feature.aichat.domain.usecase.GetAiChatHistoryByUserId
import com.teknohole.serakarsa.feature.aichat.domain.usecase.SendAiChatByUserId
import com.teknohole.serakarsa.feature.aichat.domain.usecase.StreamAiResponseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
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
import java.util.UUID
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val getAiChatHistoryUseCase: GetAiChatHistoryByUserId,
    private val sendAiChatUseCase: SendAiChatByUserId,
    private val streamAiResponseUseCase: StreamAiResponseUseCase,
    private val deleteAiChatHistoriesByUserId: DeleteAiChatHistoriesByUserId,

    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,

    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val routeData = savedStateHandle.toRoute<AiChatRoute>()
    val userId = routeData.userId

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
        loadChatHistory(userId)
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

    private fun loadChatHistory(userId: String) = viewModelScope.launch {
        _isLoading.value = true



        when (val result = getAiChatHistoryUseCase(userId)) {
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

    private fun startListeningStream(userId: String, messageId: String, lastEventId: Int? = null) {
        aiStreamJob?.cancel()
        activateStreamMessageId = messageId

        aiStreamJob = viewModelScope.launch {
            try {
                streamAiResponseUseCase(
                    userId = userId,
                    messageId = messageId,
                    lastEventId = lastEventId,
                ).collect { result ->
                    when (result) {
                        is Resource.Success -> {
                            val event = result.data
                            val targetId = event.messageId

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
                                    replaceBubbleTextFinal(targetId, event.content)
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
        val text = uiState.value.inputText.value.trim()
        if (text.isBlank() || _isSending.value) return

        viewModelScope.launch {
            onInputTextChange("")
            _isSending.value = true

            val userMsgId = UUID.randomUUID().toString()
            val userChatMessage = ChatMessage(
                id = userMsgId,
                text = text,
                isUser = true,
                timestamp = System.currentTimeMillis()
            )
            val userBubble =
                ChatBubbleUiItem(message = userChatMessage, uiId = "message:$userMsgId")

            val tempAiPlaceholderId = UUID.randomUUID().toString()
            val aiChatMessage = ChatMessage(
                id = tempAiPlaceholderId,
                text = "",
                isUser = false,
                timestamp = System.currentTimeMillis()
            )
            val aiBubblePlaceholder = ChatBubbleUiItem(
                message = aiChatMessage,
                isTyping = true,
                uiId = "message:$tempAiPlaceholderId"
            )

            _chatMessages.update { list -> list + userBubble + aiBubblePlaceholder }

            val request = AiChatSendRequest(message = text)
            when (val result = sendAiChatUseCase(userId, request)) {
                is Resource.Success -> {
                    _isSending.value = false
                    val serverMsgId = result.data.messageId

                    if (serverMsgId.isNotEmpty()) {
                        _chatMessages.update { list ->
                            list.map { bubble ->
                                if (bubble.message.id == tempAiPlaceholderId) {
                                    bubble.copy(
                                        message = bubble.message.copy(id = serverMsgId),
                                        uiId = bubble.uiId
                                    )
                                } else bubble
                            }
                        }
                    }
                    startListeningStream(
                        userId = userId, messageId = serverMsgId
                    )
                }

                is Resource.Error -> {
                    _errorMessage.value = result.error.asUiText()
                    _isSending.value = false
                }

                Resource.Loading -> Unit
            }

        }
    }

    private fun updateBubbleState(messageId: String, isToolLoading: Boolean) {
        val isMessageFound = _chatMessages.value.any {
            it.message.id == messageId
        }

        Log.d(
            "AI_TOOL",
            "Message ID: $messageId, " +
                    "Loading: $isToolLoading, " +
                    "Found: $isMessageFound"
        )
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
        if (_isDeletingHistories.value) return@launch
        _isDeletingHistories.value = true

        when (val result = deleteAiChatHistoriesByUserId(userId)) {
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