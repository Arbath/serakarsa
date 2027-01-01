package com.teknohole.serakarsa.core.network.sse

import kotlin.random.Random

object SseReconnectPolicy {

    fun shouldRetry(responseCode: Int?): Boolean {
        return when (responseCode) {
            null -> true
            400, 425, 429 -> true //gangguan sementara atau rate limiting
            204 -> false
            in 200..299 -> true
            in 500..599 -> true //error server
            else -> false //error lainnya dianggap permanen
        }
    }

    //    menghitung interval reconnect menggunakan exponential backoff
    fun calculateDelay(
        attempt: Int,
        initialDelayMs: Long = 1_000L,
        maxDelayMs: Long = 30_000L
    ): Long {
        require(initialDelayMs in 1..maxDelayMs)
        var upperBound = initialDelayMs

        repeat(attempt.coerceIn(0, 30)) {
            upperBound = (upperBound * 2).coerceAtMost(maxDelayMs)
        }
        val lowerBound = (upperBound / 2).coerceAtLeast(initialDelayMs)

        return Random.nextLong(
            from = lowerBound,
            until = upperBound + 1
        )
    }

    //    menaikkan retry attempt
    fun nextAttempt(attempt: Int, maxRetryAttempt: Int = 5): Int {
        return (attempt + 1).coerceAtMost(maxRetryAttempt)
    }
}