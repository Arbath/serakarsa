package com.teknohole.serakarsa.feature.iot.data.source.remote.api

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.network.BuildConfig
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.SensorTelemetryEventDto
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

class IotStreamingApiImpl @Inject constructor(
    private val eventSourceFactory: EventSource.Factory,
    private val gson: Gson
) : IotStreamingApi {
    override fun streamingIotSensorApiResponse(
        deviceId: String,
        sensorId: String
    ): Flow<Resource<SensorTelemetryEventDto, NetworkError>> = callbackFlow {
        val url = BuildConfig.BASE_URL
            .toHttpUrlOrNull()
            ?.newBuilder()
            ?.addPathSegments(
                "iot/stream/device/$deviceId/sensor/$sensorId"
            )
            ?.build()

        if (url == null) {
            trySend(
                Resource.Error(NetworkError.UnknownError)
            )
            close()
            return@callbackFlow
        }
// simpan id event terakhir untuk mendukung SSE resume
        val lastEventId = AtomicReference<String?>(null)

        val reconnectJob = launch {
            var retryAttempt = 0
            while (currentCoroutineContext().isActive) {
                val receivedTelemetry = AtomicBoolean(false)
                val termination = CompletableDeferred<SseConnectionTermination>()

                val requestBuilder = Request.Builder()
                    .url(url)
                    .header("Accept", "text/event-stream")
                    .header("Cache-Control", "no-cache")
                    .get()

//                sertakan id event terakhir jika ada
                lastEventId.get()?.let { eventId ->
                    requestBuilder.header("Last-Event-ID", eventId)
                }

                val listener = object : EventSourceListener() {
                    override fun onOpen(eventSource: EventSource, response: Response) {
                        Log.d(
                            "IOT_SENOR_STREAM",
                            "SSE connected: sensor $sensorId"
                        )
                    }

                    override fun onEvent(
                        eventSource: EventSource,
                        id: String?,
                        type: String?,
                        data: String
                    ) {
//                        simpan id terakhir
                        if (id != null) {
                            lastEventId.set(
                                id.takeIf { it.isNotEmpty() }
                            )
                        }

                        if (data.isBlank()) return

                        try {
                            val event = gson.fromJson(
                                data, SensorTelemetryEventDto::class.java
                            )

                            if (event == null || event.data == null) {
                                Log.w(
                                    "IOT_SENSOR_STREAM",
                                    "format data tidak valid"
                                )
                                trySend(
                                    Resource.Error(
                                        NetworkError.ApiMessage(
                                            "Format data tidak valid"
                                        )
                                    )
                                )

                                return
                            }
//                            tandai koneksi berhasil menerima telemetry
                            receivedTelemetry.set(true)

                            trySend(
                                Resource.Success(event)
                            )

                        } catch (_: JsonParseException) {
                            Log.e(
                                "IOT_SENSOR_STREAM",
                                "Failed to parse telemetry"
                            )
                            trySend(
                                Resource.Error(NetworkError.UnknownError)
                            )
                        }
                    }

                    override fun onClosed(eventSource: EventSource) {
                        Log.w(
                            "IOT_SENSOR_STREAM",
                            "SSE connection closed: sensor=$sensorId"
                        )
                        termination.complete(
                            SseConnectionTermination.Closed
                        )
                    }

                    override fun onFailure(
                        eventSource: EventSource,
                        t: Throwable?,
                        response: Response?
                    ) {
                        Log.e(
                            "IOT_SENSOR_STREAM",
                            """
                                    SSE connection failed
                                    Sensor ID: $sensorId
                                    HTTP Code: ${response?.code}
                                    Exception: ${t?.javaClass?.simpleName}
                                    Message: ${t?.message}
                                    """.trimIndent(),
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

//                buat koneksi SSE baru
                val eventSource = try {
                    eventSourceFactory.newEventSource(
                        requestBuilder.build(),
                        listener
                    )
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    Log.e(
                        "IOT_SENSOR_STREAM",
                        "Failed to create EventSource",
                        e
                    )
                    termination.complete(
                        SseConnectionTermination.Failure(
                            responseCode = null,
                            cause = e
                        )
                    )
                    null
                }

//                tunggu koneksi berhasil atau mengalami kegagalan
                val result = try {
                    termination.await()
                } finally {
                    eventSource?.cancel()
                }

//                jangan reconnect jika flow sudah dibatalkan
                if (!currentCoroutineContext().isActive) break

                val shouldReconnect = when (result) {
                    SseConnectionTermination.Closed -> true
                    is SseConnectionTermination.Failure -> {
                        SseReconnectPolicy.shouldRetry(result.responseCode)
                    }
                }

                trySend(
                    Resource.Error(
                        NetworkError.ApiMessage(
                            result.toErrorMessage()
                        )
                    )
                )

                if (!shouldReconnect) {
                    Log.e(
                        "IOT_SENSOR_STREAM",
                        "Reconnect stopped. non-retryable error: ${result.toErrorMessage()}"
                    )
                    close()
                    break
                }

//                reset retry jika koneksi sebelumnya telah menerima telemetry
                if (receivedTelemetry.get()) {
                    retryAttempt = 0
                }

                val reconnectDelay = SseReconnectPolicy.calculateDelay(retryAttempt)

                Log.w(
                    "IOT_SENSOR_STREAM",
                    "Reconnect sensor=$sensorId " +
                            "in ${reconnectDelay}ms, " +
                            "attempt=${retryAttempt + 1}"
                )

                delay(reconnectDelay.milliseconds)

                retryAttempt = SseReconnectPolicy.nextAttempt(retryAttempt)
            }
        }

        awaitClose {
            Log.d(
                "IOT_SENSOR_STREAM",
                "Closing sensor=$sensorId stream"
            )
            reconnectJob.cancel()
        }
    }

    private fun SseConnectionTermination.toErrorMessage(): String {
        return when (this) {
            SseConnectionTermination.Closed -> {
                "Koneksi streaming sensor ditutup oleh server"
            }

            is SseConnectionTermination.Failure -> {
                when (responseCode) {
                    401 -> "Sesi autentikasi tidak valid"
                    403 -> "Tidak memiliki akses ke sensor ini"
                    404 -> "Endpoint streaming sensor tidak ditemukan"
                    null -> "Koneksi streaming sensor terputus"
                    else -> "Koneksi streaming sensor gagal (HTTP $responseCode)"
                }
            }
        }
    }
}