package com.teknohole.serakarsa.feature.aichat

import com.google.gson.Gson
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.aichat.data.repository.AiChatRepositoryImpl
import com.teknohole.serakarsa.feature.aichat.data.source.remote.api.AiChatApiService
import com.teknohole.serakarsa.feature.aichat.data.source.remote.api.AiChatStreamingApiImpl
import com.teknohole.serakarsa.feature.aichat.data.source.remote.source.AiChatRemoteDataSourceImpl
import com.teknohole.serakarsa.feature.aichat.domain.model.request.AiChatSendRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AiChatContractTest {
    private val requests = mutableListOf<Request>()
    private val streams = mutableListOf<Request>()
    private val streaming = AiChatStreamingApiImpl(object : EventSource.Factory {
        override fun newEventSource(request: Request, listener: EventSourceListener): EventSource {
            streams += request
            val source = object : EventSource {
                override fun request() = request
                override fun cancel() = Unit
            }
            val token = """{"success":true,"data":{"message_id":"m","content":"Hai"}}"""
            listener.onEvent(source, "1", "token", token)
            if (streams.size == 1) listener.onClosed(source)
            else listener.onEvent(source, "2", "done", """{"success":true,"data":{"message_id":"m"}}""")
            return source
        }
    }, Gson())

    private fun repository(status: Int, json: String): AiChatRepositoryImpl {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            requests += chain.request()
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(status).message("Test")
                .body(json.toResponseBody("application/json".toMediaType())).build()
        }.build()
        val service = Retrofit.Builder().baseUrl("https://example.invalid/api/")
            .client(client).addConverterFactory(GsonConverterFactory.create())
            .build().create(AiChatApiService::class.java)
        return AiChatRepositoryImpl(AiChatRemoteDataSourceImpl(streaming, service, Dispatchers.IO))
    }

    @Test
    fun acceptedMessageUsesServerId() = runBlocking {
        val repo = repository(202, """{"success":true,"data":{"message_id":"m","status":"processing"}}""")
        val result = repo.sendAiChat(AiChatSendRequest("Halo"))
        assertEquals("m", (result as Resource.Success).data.messageId)
        assertEquals("POST", requests.single().method)
        assertEquals("/api/agent/chat", requests.single().url.encodedPath)
    }

    @Test
    fun busyChatReportsConflict() = runBlocking {
        val repo = repository(409, """{"success":false,"code":"CHAT_IN_PROGRESS"}""")
        val result = repo.sendAiChat(AiChatSendRequest("Halo")) as Resource.Error
        assertTrue((result.error as NetworkError.ApiMessage).message.contains("masih memproses"))
    }

    @Test
    fun historyAndClearUseAuthenticatedRoutes() = runBlocking {
        val repo = repository(200, """{"success":true,"data":{"messages":[{"role":"user","content":"Halo","created_at":"2026-01-01T00:00:00Z"}]}}""")
        assertEquals("Halo", (repo.getAiChatHistory() as Resource.Success).data.single().text)
        val clear = repository(200, """{"success":true,"data":{"cleared":true}}""")
        assertTrue(clear.deleteAiChatHistories() is Resource.Success)
        assertEquals(listOf("GET /api/agent/chat/history", "DELETE /api/agent/chat"),
            requests.map { it.method + " " + it.url.encodedPath })
    }

    @Test
    fun reconnectResumesWithoutDuplicatingToken() = runTest {
        val events = streaming.streamAiResponse("m").toList()
        assertEquals(2, events.size)
        assertEquals(2, streams.size)
        assertTrue(streams.first().url.encodedPath.endsWith("/agent/chat/response"))
        assertEquals("m", streams.last().url.queryParameter("message_id"))
        assertEquals("1", streams.last().url.queryParameter("last_event_id"))
    }

    @Test
    fun readsPendingAndPostsAnExplicitRejection() = runBlocking {
        val list = repository(200, """{"success":true,"data":{"approvals":[{"approval_id":"a","message_id":"m","summary":"Pompa","args":{"relay":["R1"]}}]}}""")
        val active = list.pendingApprovals() as Resource.Success
        assertEquals("R1", active.data.single().details.single().second)
        assertEquals("/api/agent/chat/approvals", requests.last().url.encodedPath)
        val decision = repository(200, """{"success":true,"data":{"approval_id":"a","status":"rejected","result":"Batal"}}""")
        val result = decision.resolveApproval("a", false) as Resource.Success
        assertEquals("rejected", result.data.status)
        assertEquals("/api/agent/chat/approval/a", requests.last().url.encodedPath)
        val buffer = okio.Buffer()
        requests.last().body!!.writeTo(buffer)
        assertEquals("""{"approved":false}""", buffer.readUtf8())
    }
}
