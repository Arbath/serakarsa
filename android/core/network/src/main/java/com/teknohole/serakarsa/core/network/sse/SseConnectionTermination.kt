package com.teknohole.serakarsa.core.network.sse

sealed interface SseConnectionTermination {
    object Closed : SseConnectionTermination
    data class Failure(
        val responseCode: Int?,
        val cause: Throwable?
    ) : SseConnectionTermination
}