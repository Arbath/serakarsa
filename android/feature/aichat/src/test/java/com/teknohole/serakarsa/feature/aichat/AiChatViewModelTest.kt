package com.teknohole.serakarsa.feature.aichat

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEvent
import com.teknohole.serakarsa.feature.aichat.domain.model.ChatMessage
import com.teknohole.serakarsa.feature.aichat.domain.model.request.AiChatSendRequest
import com.teknohole.serakarsa.feature.aichat.domain.model.response.AiChatSendResponse
import com.teknohole.serakarsa.feature.aichat.domain.repository.AiChatRepository
import com.teknohole.serakarsa.feature.aichat.domain.usecase.DeleteAiChatHistoriesUseCase
import com.teknohole.serakarsa.feature.aichat.domain.usecase.GetAiChatHistoryUseCase
import com.teknohole.serakarsa.feature.aichat.domain.usecase.SendAiChatUseCase
import com.teknohole.serakarsa.feature.aichat.domain.usecase.StreamAiResponseUseCase
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.AiChatViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AiChatViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val response = CompletableDeferred<Resource<AiChatSendResponse, NetworkError>>()
    private val streamFinished = CompletableDeferred<Unit>()
    private var sends = 0
    private val repository = object : AiChatRepository {
        override suspend fun getAiChatHistory() = Resource.Success(emptyList<ChatMessage>())
        override suspend fun deleteAiChatHistories() = Resource.Success(Unit)
        override suspend fun sendAiChat(request: AiChatSendRequest): Resource<AiChatSendResponse, NetworkError> {
            sends++
            return response.await()
        }
        override fun streamAiResponse(messageId: String, lastEventId: Int?) =
            flow<Resource<AiStreamEvent, NetworkError>> { streamFinished.await() }
    }

    private lateinit var model: AiChatViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        model = AiChatViewModel(
            GetAiChatHistoryUseCase(repository), SendAiChatUseCase(repository),
            StreamAiResponseUseCase(repository), DeleteAiChatHistoriesUseCase(repository), dispatcher
        )
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun conflictPreservesDraftWithoutAddingBubbles() = runTest {
        model.uiState.launchIn(backgroundScope)
        runCurrent()
        model.onInputTextChange("Halo")
        model.sendMessage()
        response.complete(Resource.Error(NetworkError.ApiMessage("Sera masih memproses pesan")))
        runCurrent()
        val state = model.uiState.value
        assertEquals("Halo", state.inputText.value)
        assertNotNull(state.errorMessage)
        assertFalse(state.isSending)
        assertTrue(state.chatMessages.isEmpty())
    }

    @Test
    fun acceptedMessagePreservesNewDraftAndBlocksDuplicateUntilDone() = runTest {
        model.uiState.launchIn(backgroundScope)
        runCurrent()
        model.onInputTextChange("Pertama")
        model.sendMessage()
        model.onInputTextChange("Kedua")
        response.complete(Resource.Success(AiChatSendResponse("m")))
        runCurrent()
        model.sendMessage()
        runCurrent()
        assertEquals(1, sends)
        assertTrue(model.uiState.value.isSending)
        assertEquals("Kedua", model.uiState.value.inputText.value)
        assertEquals("Pertama", model.uiState.value.chatMessages.first().message.text)
        streamFinished.complete(Unit)
        runCurrent()
        assertFalse(model.uiState.value.isSending)
    }

    @Test
    fun messageLimitAndAcceptedDraft() = runTest {
        model.uiState.launchIn(backgroundScope)
        runCurrent()
        val limit = "a".repeat(4000)
        model.onInputTextChange(limit + "b")
        model.sendMessage()
        runCurrent()
        assertEquals(0, sends)
        model.onInputTextChange(limit)
        model.sendMessage()
        response.complete(Resource.Success(AiChatSendResponse("m")))
        streamFinished.complete(Unit)
        runCurrent()
        assertEquals(1, sends)
        assertEquals("", model.uiState.value.inputText.value)
    }
}
