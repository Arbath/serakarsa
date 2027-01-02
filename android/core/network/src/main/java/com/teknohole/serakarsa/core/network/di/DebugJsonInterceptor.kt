package com.teknohole.serakarsa.core.network.di

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer



internal class DebugJsonInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val id = "#${DebugPayloadLog.sequence.incrementAndGet()}"
        val url = request.url.newBuilder().username("").password("").fragment(null)
        request.url.queryParameterNames.filter(::sensitive).forEach { url.setQueryParameter(it, "***") }
        Log.d("OkHttp", "$id ${request.method} ${url.build()}")
        val body = request.body
        if (body != null && body.contentType()?.subtype?.endsWith("json") == true &&
            !body.isOneShot() && !body.isDuplex()
        ) {
            DebugPayloadLog.json("OkHttp", "$id Request") {
                Buffer().apply { body.writeTo(this) }.readUtf8()
            }
        }
        val start = System.nanoTime()
        val response = try {
            chain.proceed(request)
        } catch (failure: java.io.IOException) {
            Log.d("OkHttp", "$id ${failure.javaClass.simpleName}")
            throw failure
        }
        val elapsed = (System.nanoTime() - start) / 1_000_000
        Log.d("OkHttp", "$id HTTP ${response.code} (${elapsed}ms)")
        if (response.body.contentType()?.subtype?.endsWith("json") == true) {
            DebugPayloadLog.json("OkHttp", "$id Response") {
                response.peekBody(Long.MAX_VALUE).string()
            }
        }
        return response
    }

}
