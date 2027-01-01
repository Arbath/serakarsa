package com.teknohole.serakarsa.core.network.di

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer

internal class DebugJsonInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val body = request.body
        if (body != null && body.contentType()?.subtype == "json" &&
            !body.isOneShot() && !body.isDuplex()
        ) {
            logJson("Request") {
                if (body.contentLength() !in 1L..MAX_BYTES) return@logJson null
                val buffer = Buffer()
                body.writeTo(buffer)
                buffer.readUtf8()
            }
        }

        val response = chain.proceed(request)
        if (response.body.contentType()?.subtype == "json") {
            logJson("Response") {
                val preview = response.peekBody(MAX_BYTES + 1)
                if (preview.contentLength() > MAX_BYTES) null else preview.string()
            }
        }
        return response
    }

    private fun logJson(label: String, read: () -> String?) {
        val text = runCatching { read()?.let(::sanitizeJson) }.getOrNull()
            ?: "[body skipped]"
        text.chunked(3000).forEach { Log.d("OkHttp", "$label: $it") }
    }

    private companion object {
        const val MAX_BYTES = 64L * 1024
    }
}
