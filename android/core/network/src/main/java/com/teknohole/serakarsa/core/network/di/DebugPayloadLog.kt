package com.teknohole.serakarsa.core.network.di

import android.util.Log
import java.util.concurrent.atomic.AtomicLong
import com.teknohole.serakarsa.core.network.BuildConfig

object DebugPayloadLog {
    internal val sequence = AtomicLong()
    fun json(tag: String, label: String, read: () -> String) {
        if (!BuildConfig.DEBUG) return
        val text = runCatching { sanitizeJson(read()) }.getOrDefault("[invalid or unreadable JSON]")
        val parts = logParts(text)
        parts.forEachIndexed { index, part ->
            runCatching { Log.d(tag, "$label [${index + 1}/${parts.size}] $part") }
        }
    }
}

internal fun logParts(text: String): List<String> = buildList {
    var start = 0
    while (start < text.length) {
        var end = minOf(start + 1000, text.length)
        if (end < text.length && text[end - 1].isHighSurrogate()) end--
        add(text.substring(start, end))
        start = end
    }
}
