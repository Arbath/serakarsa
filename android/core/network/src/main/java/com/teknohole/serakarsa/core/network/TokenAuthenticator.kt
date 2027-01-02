package com.teknohole.serakarsa.core.network

import android.util.Log
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.core.network.source.remote.RefreshApiService
import com.teknohole.serakarsa.core.network.source.remote.RefreshTokenRequestDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

class TokenAuthenticator @Inject constructor(
//    butuh API Client terpisah untuk refresh token agar tidak terjadi Circular Dependency
    private val authPreferences: AuthPreferences,
    private val refreshApiService: RefreshApiService
) : Authenticator {
    companion object {
        private const val TAG = "TokenAuthenticator"
    }

    //    lock untuk memastikan hanya satu proses refresh dalam satu waktu
    private val refreshLock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) {
            Log.w(TAG, "Authentication retry limit reached")
            return null
        }

        val failedAccessToken = response.request
            .header("Authorization")
            ?.takeIf { it.startsWith("Bearer ", ignoreCase = true) }
            ?.substringAfter("Bearer ")
            ?.takeIf { it.isNotBlank() }
            ?: return null

        if (response.request.url.encodedPath.endsWith("/auth/refresh")) {
            return null
        }

        return synchronized(refreshLock) {
            runBlocking {
                val credentials = authPreferences.credentials()
                val session = credentials.session
                val sessionId = session.id ?: return@runBlocking null
                if (session.closing || response.request.tag(RequestSession::class.java)?.id != sessionId) {
                    return@runBlocking null
                }
                val currentAccessToken = credentials.accessToken

//                periksa apakah request lain sudah berhasil memperbarui token
                if (!currentAccessToken.isNullOrBlank() && currentAccessToken != failedAccessToken) {
                    Log.d(TAG, "Token already refreshed by another request")

                    return@runBlocking response.request.newBuilder()
                        .header("Authorization", "Bearer $currentAccessToken").build()
                }

                val currentRefreshToken = credentials.refreshToken
                if (currentRefreshToken.isNullOrBlank()) {
                    Log.w(TAG, "Refresh token is unavailable")
                    authPreferences.endSession(sessionId, expired = true)
                    return@runBlocking null
                }

                val refreshResponse = try {
                    refreshApiService.refresh(
                        RefreshTokenRequestDto(currentRefreshToken)
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Refresh request failed", e)
                    return@runBlocking null
                }

                if (refreshResponse.isSuccessful) {
                    val newTokens = refreshResponse.body()?.data

                    if (newTokens == null) {
                        Log.e(TAG, "Refresh response body is null")
                        return@runBlocking null
                    }

                    val saved = authPreferences.replaceTokens(
                        sessionId, failedAccessToken, newTokens.accessToken, newTokens.refreshToken
                    )
                    if (!saved) return@runBlocking null
                    Log.d(TAG, "Token refreshed successfully")

                    return@runBlocking response.request.newBuilder()
                        .header("Authorization", "Bearer ${newTokens.accessToken}")
                        .build()
                } else {
                    Log.w(TAG, "Refresh failed. HTTP code: ${refreshResponse.code()}")
                    if (refreshResponse.code() == 401 || refreshResponse.code() == 403) {
                        authPreferences.endSession(sessionId, expired = true)
                    }
                    return@runBlocking null
                }
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var priorResponse = response.priorResponse

        while (priorResponse != null) {
            result++
            priorResponse = priorResponse.priorResponse
        }

        return result
    }
}