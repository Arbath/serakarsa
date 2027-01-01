package com.teknohole.serakarsa.feature.aichat.data.source.remote.api

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.network.BuildConfig
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiStreamChunkDto
import com.teknohole.serakarsa.feature.aichat.data.source.remote.dto.AiStreamEventDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import com.teknohole.serakarsa.core.network.sse.SseConnectionTermination
import com.teknohole.serakarsa.core.network.sse.SseReconnectPolicy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.awaitClose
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
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class AiChatStreamingApiImpl @Inject constructor(
    private val eventSourceFactory: EventSource.Factory,
    private val gson: Gson
) : AiChatStreamingApi {
    private companion object {
        const val TAG = "AI_STREAM"
        const val MAX_RECONNECT_ATTEMPTS = 5
    }

    override fun streamAiResponse(
        userId: String,
        messageId: String,
        lastEventId: Int?
    ): Flow<Resource<AiStreamEventDto, NetworkError>> =
        callbackFlow {
            val endpoint = BuildConfig.BASE_URL
                .toHttpUrlOrNull()
                ?.newBuilder()
                ?.addPathSegments("agent/chat/$userId/response")
                ?.build()

//            hentikan stream kalau url tidak valid
            if (endpoint == null) {
                trySend(Resource.Error(NetworkError.UnknownError))
                close()
                return@callbackFlow
            }
//            simpan id event terakhir untuk proses resume
            val latestEventId = AtomicReference(lastEventId)

//            token type untuk parsing response
            val responseType = object : TypeToken<BaseResponse<AiStreamChunkDto>>() {}.type

            val reconnectJob = launch {
                var retryAttempt = 0

                while (currentCoroutineContext().isActive) {
//                    menunggu koneksi berakhir atau mengalami kegagalan
                    val termination = CompletableDeferred<SseConnectionTermination>()

//                    menandai apakah koneksi berhasil menerima event
                    val receivedEvent = AtomicBoolean(false)

//                    menandai apakah streaming selesai secara normal atau terminal
                    val streamFinished = AtomicBoolean(false)

//                    membentuk url baru untuk setiap percobaan koneksi
                    val requestUrl = endpoint.newBuilder().apply {
                        addQueryParameter("message_id", messageId)

                        latestEventId.get()
                            ?.let { addQueryParameter("last_event_id", it.toString()) }

                    }.build()

                    val request = Request.Builder()
                        .url(requestUrl)
                        .header("Accept", "text/event-stream")
                        .header("Cache-Control", "no-cache")
                        .get()
                        .build()

                    val listener = object : EventSourceListener() {
                        override fun onOpen(eventSource: EventSource, response: Response) {
                            Log.d(
                                TAG,
                                "SSE connected, Message ID: $messageId"
                            )
                        }

                        override fun onEvent(
                            eventSource: EventSource,
                            id: String?,
                            type: String?,
                            data: String
                        ) {
                            id?.toIntOrNull()?.let { eventId ->
                                latestEventId.set(eventId)
                            }

                            if (data.isBlank()) return

                            try {
                                val response: BaseResponse<AiStreamChunkDto> =
                                    gson.fromJson(data, responseType) ?: return

                                if (!response.success) {
                                    val errorMessage = response.message ?: "Koneksi stream terputus"
                                    trySend(
                                        Resource.Error(
                                            NetworkError.ApiMessage(errorMessage)
                                        )
                                    )
                                    streamFinished.set(true)
                                    termination.complete(SseConnectionTermination.Closed)
                                    return
                                }

                                val chunkDto = response.data ?: return
                                val eventDto = AiStreamEventDto(
                                    eventType = type,
                                    chunk = chunkDto
                                )

                                trySend(Resource.Success(eventDto))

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
                                Log.e(
                                    TAG,
                                    "Failed to parse SSE event",
                                    e
                                )

                                trySend(
                                    Resource.Error(NetworkError.UnknownError)
                                )
                            }
                        }

                        override fun onClosed(eventSource: EventSource) {
                            Log.w(
                                TAG,
                                "SSE connection closed"
                            )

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
                            Log.w(
                                TAG,
                                "SSE connection failed. HTTP code: ${response?.code}",
                                t
                            )

                            termination.complete(
                                SseConnectionTermination.Failure(
                                    responseCode = response?.code,
                                    cause = t
                                )
                            )
                        }
                    }

//                    membuka koneksi sse
                    val eventSource = try {
                        eventSourceFactory.newEventSource(request, listener)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to create EventSource", e)

                        termination.complete(
                            SseConnectionTermination.Failure(
                                responseCode = null,
                                cause = e
                            )
                        )

                        null
                    }

//                    tunggu hingga koneksi ditutup atau gagal
                    val result = try {
                        termination.await()
                    } finally {
                        eventSource?.cancel()
                    }

//                    hentikan proses jika collector membatalkan flow
                    if (!currentCoroutineContext().isActive) break

//                    done atau error terminal tidak boleh memicu reconnect
                    if (streamFinished.get()) {
                        close()
                        break
                    }

                    val responseCode = when (result) {
                        SseConnectionTermination.Closed -> null
                        is SseConnectionTermination.Failure -> result.responseCode
                    }

//                    periksa apakah error masih bisa dicoba kembali
                    val shouldTry = SseReconnectPolicy.shouldRetry(responseCode)

                    if (!shouldTry) {
                        Log.e(
                            TAG,
                            "Reconnect stopped. Non-retryable HTTP: $responseCode"
                        )

                        trySend(
                            Resource.Error(
                                NetworkError.ApiMessage(
                                    getConnectionErrorMessage(responseCode)
                                )
                            )
                        )
                        close()
                        break
                    }

//                    reset retry counter jika sebelumnya berhasil menerima event
                    if (receivedEvent.get()) {
                        retryAttempt = 0
                    }

                    if (retryAttempt >= MAX_RECONNECT_ATTEMPTS) {
                        Log.e(
                            TAG,
                            "Reconnect stopped. Max retry attempts reached."
                        )
                        trySend(
                            Resource.Error(
                                NetworkError.ApiMessage(
                                    "Koneksi AI terputus setelah beberapa percobaan"
                                )
                            )
                        )

                        close()
                        break
                    }

//                    hitung waktu tunggu sebelum reconnect
                    val reconnectDelay = SseReconnectPolicy.calculateDelay(retryAttempt)

                    Log.w(
                        TAG,
                        "Reconnect in ${reconnectDelay}ms, attempt ${retryAttempt + 1}/$MAX_RECONNECT_ATTEMPTS"
                    )

//                    tunggu sesuai exponential backoff
                    delay(reconnectDelay.milliseconds)

                    retryAttempt =
                        SseReconnectPolicy.nextAttempt(retryAttempt, MAX_RECONNECT_ATTEMPTS)
                }
            }

//            bersihkan seluruh proses jika collector membatalkan flow
            awaitClose {
                Log.d(TAG, "Cancelling AI Stream")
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