package com.teknohole.serakarsa.core.network.di

import okhttp3.Interceptor
import okhttp3.RequestBody
import okhttp3.Response
import okio.BufferedSink

/** A confirmation may already have activated hardware when the connection fails. */
internal class SingleAttemptInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val body = request.body
        if (body == null || request.method != "POST" ||
            !request.url.encodedPath.contains("/agent/chat/approval/")
        ) return chain.proceed(request)

        val once = object : RequestBody() {
            override fun contentType() = body.contentType()
            override fun contentLength() = body.contentLength()
            override fun writeTo(sink: BufferedSink) = body.writeTo(sink)
            override fun isOneShot() = true
        }
        return chain.proceed(request.newBuilder().post(once).build())
    }
}
