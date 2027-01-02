package com.teknohole.serakarsa.feature.aichat

import com.teknohole.serakarsa.feature.aichat.presentation.aichat.DecisionState

import com.teknohole.serakarsa.feature.aichat.domain.model.Approval
import com.teknohole.serakarsa.feature.aichat.domain.model.ApprovalResult

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.google.gson.JsonParser
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEvent
import com.teknohole.serakarsa.feature.aichat.domain.model.AiStreamEventType
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.AiToolStatus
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
    private var events = emptyList<AiStreamEvent>()
    private var sends = 0
    private var actions = emptyList<Approval>()
    private var decisions = 0
    private val repository = object : AiChatRepository {
        override suspend fun pendingApprovals() = Resource.Success(actions)
        override suspend fun resolveApproval(id: String, approved: Boolean): Resource<ApprovalResult, NetworkError> {
            decisions++
            if (!approved) return Resource.Error(NetworkError.UnknownError)
            return Resource.Success(ApprovalResult(id, "approved", "OK"))
        }

        override suspend fun getAiChatHistory() = Resource.Success(emptyList<ChatMessage>())
        override suspend fun deleteAiChatHistories() = Resource.Success(Unit)
        override suspend fun sendAiChat(request: AiChatSendRequest): Resource<AiChatSendResponse, NetworkError> {
            sends++
            return response.await()
        }
        override fun streamAiResponse(messageId: String, lastEventId: Int?) =
            flow<Resource<AiStreamEvent, NetworkError>> {
                events.forEach { emit(Resource.Success(it)) }
                streamFinished.await()
            }
    }

    private lateinit var model: AiChatViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        model = AiChatViewModel(
            GetAiChatHistoryUseCase(repository), SendAiChatUseCase(repository),
            StreamAiResponseUseCase(repository), DeleteAiChatHistoriesUseCase(repository), dispatcher, repository
        )
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun scheduleApprovalDuringStreamKeepsBothActivitiesAndOnePendingCard() = runTest {
        model.uiState.launchIn(backgroundScope)
        runCurrent()
        actions = listOf(Approval("a", "m", "relay", "Jadwal R1", emptyList(), null))
        fun event(seq: Int, type: AiStreamEventType, text: String, metadata: String) =
            AiStreamEvent("m", type, text, JsonParser.parseString(metadata), "", seq)
        events = listOf(
            event(1, AiStreamEventType.TOOL_CALL, "search_cultivation_guide", """{"id":"1"}"""),
            event(2, AiStreamEventType.TOOL_RESULT, "", """{"tool_call_id":"1","tool":"search_cultivation_guide"}"""),
            event(3, AiStreamEventType.TOOL_CALL, "tool_schedule_relay", """{"id":"2"}"""),
            event(4, AiStreamEventType.APPROVAL_REQUIRED, "", "{}"),
            event(5, AiStreamEventType.TOOL_RESULT, "", """{"tool_call_id":"2","tool":"tool_schedule_relay"}""")
        )
        model.onInputTextChange("Jadwalkan penyiraman")
        model.sendMessage()
        response.complete(Resource.Success(AiChatSendResponse("m")))
        runCurrent()
        val chips = model.uiState.value.chatMessages.last().toolActivities
        assertEquals(listOf("Mencari panduan budidaya", "Menyiapkan jadwal relay"), chips.map { it.label })
        assertEquals(AiToolStatus.Unconfirmed, chips.last().status)
        assertEquals(actions.single(), model.approvals.cards.value.single().action)
        assertEquals(0, decisions)
        streamFinished.complete(Unit)
        runCurrent()
    }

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

    @Test
    fun approvalsAreDeduplicatedAndNeverAutomaticallyResubmitted() = runTest {
        val first = Approval("a", "m", "relay", "Pompa", emptyList(), null)
        actions = listOf(first, first, first.copy(id = "b"), first.copy(id = "c", expiresAt = 1))
        val controller = model.approvals
        controller.refresh()
        runCurrent()
        controller.decide("a", true)
        controller.decide("a", true)
        controller.decide("b", false)
        controller.decide("c", true)
        actions = emptyList()
        runCurrent()
        assertEquals(2, decisions)
        assertEquals(
            listOf(DecisionState.Approved, DecisionState.Unknown, DecisionState.Expired),
            controller.cards.value.map { it.state }
        )
        controller.receive(ApprovalResult("b", "rejected", "Batal"))
        assertEquals(DecisionState.Rejected, controller.cards.value[1].state)
        controller.clearHistory()
        assertTrue(controller.cards.value.isEmpty())
    }
}
