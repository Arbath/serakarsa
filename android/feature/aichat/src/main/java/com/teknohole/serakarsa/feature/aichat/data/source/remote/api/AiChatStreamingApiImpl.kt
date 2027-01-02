package com.teknohole.serakarsa.feature.aichat.data.source.remote.api

import com.teknohole.serakarsa.core.network.di.DebugPayloadLog

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.network.BuildConfig
import com.teknohole.serakarsa.core.network.model.BaseResponse
import com.teknohole.serakarsa.core.network.sse.SseConnectionTermination
import com.teknohole.serakarsa.core.network.sse.SseReconnectPolicy
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiStreamChunkDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiStreamEventDto
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import okhttp3.Response
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener

class AiChatStreamingApiImpl @Inject constructor(
    private val eventSourceFactory: EventSource.Factory,
    private val gson: Gson
) : AiChatStreamingApi {
    private companion object {
        const val MAX_RECONNECT_ATTEMPTS = 5
    }

    override fun streamAiResponse(
        messageId: String,
        lastEventId: Int?
    ): Flow<Resource<AiStreamEventDto, NetworkError>> =
        callbackFlow {
            val endpoint = BuildConfig.BASE_URL
                .toHttpUrlOrNull()
                ?.newBuilder()
                ?.addPathSegments("agent/chat/response")
                ?.build()

            // hentikan stream kalau url tidak valid
            if (endpoint == null) {
                trySendBlocking(Resource.Error(NetworkError.UnknownError))
                close()
                return@callbackFlow
            }
            // simpan id event terakhir untuk proses resume
            val eventNumber = java.util.concurrent.atomic.AtomicLong()
            val latestEventId = AtomicReference(lastEventId)

            // token type untuk parsing response
            val responseType = object : TypeToken<BaseResponse<AiStreamChunkDto>>() {}.type

            val reconnectJob = launch {
                var retryAttempt = 0

                while (currentCoroutineContext().isActive) {
                    // menunggu koneksi berakhir atau mengalami kegagalan
                    val termination = CompletableDeferred<SseConnectionTermination>()

                    // menandai apakah koneksi berhasil menerima event
                    val receivedEvent = AtomicBoolean(false)

                    // menandai apakah streaming selesai secara normal atau terminal
                    val streamFinished = AtomicBoolean(false)

                    // membentuk url baru untuk setiap percobaan koneksi
                    val resumeFrom = latestEventId.get()
                    val requestUrl = endpoint.newBuilder().apply {
                        addQueryParameter("message_id", messageId)

                        resumeFrom
                            ?.let { addQueryParameter("last_event_id", it.toString()) }

                    }.build()

                    val request = Request.Builder()
                        .url(requestUrl)
                        .header("Accept", "text/event-stream")
                        .header("Cache-Control", "no-cache")
                        .get()
                        .build()

                    val listener = object : EventSourceListener() {
                        override fun onEvent(
                            eventSource: EventSource,
                            id: String?,
                            type: String?,
                            data: String
                        ) {
                            if (termination.isCompleted || data.isBlank()) return
                            DebugPayloadLog.json(
                                "AiChatStream",
                                "$messageId #${eventNumber.incrementAndGet()} id=$id type=$type"
                            ) { data }

                            try {
                                val response: BaseResponse<AiStreamChunkDto> =
                                    gson.fromJson(data, responseType) ?: return

                                if (!response.success) {
                                    val errorMessage = response.message ?: "Koneksi stream terputus"
                                    trySendBlocking(
                                        Resource.Error(
                                            NetworkError.ApiMessage(errorMessage)
                                        )
                                    )
                                    streamFinished.set(true)
                                    termination.complete(SseConnectionTermination.Closed)
                                    return
                                }

                                val chunkDto = response.data ?: return
                                if (!chunkDto.messageId.isNullOrBlank() && chunkDto.messageId != messageId) return
                                val eventType = type?.takeIf { it.isNotBlank() } ?: chunkDto.type
                                val cursor = id?.toIntOrNull() ?: chunkDto.seq
                                if (cursor != null && cursor >= 0 && eventType != "connected") {
                                    if (cursor > (latestEventId.get() ?: -1)) {
                                        latestEventId.set(cursor)
                                        receivedEvent.set(true)
                                    } else if (eventType == "token" && cursor <= (resumeFrom ?: -1)) {
                                        return
                                    }
                                }
                                val eventDto = AiStreamEventDto(
                                    eventType = type,
                                    chunk = chunkDto.copy(seq = cursor)
                                )

                                trySendBlocking(Resource.Success(eventDto))

                                val normalEventType = sequenceOf(
                                    type, chunkDto.type
                                ).mapNotNull {
                                    it?.trim()?.takeIf(String::isNotEmpty)
                                }.firstOrNull {
                                    it.equals("done", ignoreCase = true) || it.equals(
                                        "error",
                                        ignoreCase = true
                                    )
                                }

                                if (normalEventType != null) {
                                    streamFinished.set(true)
                                    termination.complete(SseConnectionTermination.Closed)
                                }
                            } catch (e: JsonParseException) {
                                trySendBlocking(Resource.Error(NetworkError.UnknownError))
                                streamFinished.set(true)
                                termination.complete(SseConnectionTermination.Closed)
                            }
                        }

                        override fun onClosed(eventSource: EventSource) {
                            // Biarkan reconnect loop menentukan tindakan selanjutnya.
                            termination.complete(
                                SseConnectionTermination.Closed
                            )
                        }

                        override fun onFailure(
                            eventSource: EventSource,
                            t: Throwable?,
                            response: Response?
                        ) {
                            termination.complete(
                                SseConnectionTermination.Failure(
                                    responseCode = response?.code,
                                    cause = t
                                )
                            )
                        }
                    }

                    // membuka koneksi sse
                    val eventSource = try {
                        eventSourceFactory.newEventSource(request, listener)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        termination.complete(
                            SseConnectionTermination.Failure(
                                responseCode = null,
                                cause = e
                            )
                        )

                        null
                    }

                    // tunggu hingga koneksi ditutup atau gagal
                    val result = try {
                        termination.await()
                    } finally {
                        eventSource?.cancel()
                    }

                    // hentikan proses jika collector membatalkan flow
                    if (!currentCoroutineContext().isActive) break

                    // done atau error terminal tidak boleh memicu reconnect
                    if (streamFinished.get()) {
                        close()
                        break
                    }

                    val responseCode = when (result) {
                        SseConnectionTermination.Closed -> null
                        is SseConnectionTermination.Failure -> result.responseCode
                    }

                    // periksa apakah error masih bisa dicoba kembali
                    val shouldTry = SseReconnectPolicy.shouldRetry(responseCode)

                    if (!shouldTry) {
                        trySendBlocking(
                            Resource.Error(
                                NetworkError.ApiMessage(
                                    getConnectionErrorMessage(responseCode)
                                )
                            )
                        )
                        close()
                        break
                    }

                    // reset retry counter jika sebelumnya berhasil menerima event
                    if (receivedEvent.get()) {
                        retryAttempt = 0
                    }

                    if (retryAttempt >= MAX_RECONNECT_ATTEMPTS) {
                        trySendBlocking(
                            Resource.Error(
                                NetworkError.ApiMessage(
                                    "Koneksi AI terputus setelah beberapa percobaan"
                                )
                            )
                        )

                        close()
                        break
                    }

                    // hitung waktu tunggu sebelum reconnect
                    val reconnectDelay = SseReconnectPolicy.calculateDelay(retryAttempt)

                    // tunggu sesuai exponential backoff
                    delay(reconnectDelay.milliseconds)

                    retryAttempt =
                        SseReconnectPolicy.nextAttempt(retryAttempt, MAX_RECONNECT_ATTEMPTS)
                }
            }

            // bersihkan seluruh proses jika collector membatalkan flow
            awaitClose {
                reconnectJob.cancel()
            }
        }

    private fun getConnectionErrorMessage(
        responseCode: Int?
    ): String {
        return when (responseCode) {
            401 -> "Sesi autentikasi tidak valid"
            403 -> "Tidak memiliki akses ke AI"
            404 -> "Endpoint streaming AI tidak ditemukan"
            429 -> "Terlalu banyak permintaan. Silakan coba kembali."
            null -> "Koneksi AI terputus"
            else -> "Koneksi AI gagal (HTTP $responseCode)"
        }
    }
}