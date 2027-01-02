package com.teknohole.serakarsa.core.network

import com.teknohole.serakarsa.core.datastore.AuthPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(private val authPreferences: AuthPreferences) :
    Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking {
            authPreferences.getAccessToken().first()
        }

        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()

        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        } else {
            requestBuilder.removeHeader("Authorization")
        }

        if (originalRequest.header("Accept").isNullOrBlank()) {
            requestBuilder.addHeader("Accept", "application/json")
        }

        return chain.proceed(requestBuilder.build())
    }

}