package com.teknohole.serakarsa.core.datastore

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex

data class AuthSession(
    val id: String?,
    val cleanupPending: Boolean = false,
    val expired: Boolean = false,
    val closing: Boolean = false
) {
    val acceptsPush: Boolean get() = id != null && !cleanupPending && !closing
}

class SessionCredentials(val session: AuthSession, val accessToken: String?, val refreshToken: String?)

interface AuthPreferences {
    suspend fun credentials(): SessionCredentials
    val sessionLock: Mutex
    val session: Flow<AuthSession>
    suspend fun beginLogout(sessionId: String)
    suspend fun finishCleanup()
    suspend fun endSession(sessionId: String, expired: Boolean, cleanupPending: Boolean = true)
    suspend fun replaceTokens(sessionId: String, expected: String, access: String, refresh: String): Boolean
    fun getAccessToken(): Flow<String?>
    fun getRefreshToken(): Flow<String?>

    suspend fun saveTokens(accessToken: String, refreshToken: String)
}