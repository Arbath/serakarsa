package com.teknohole.serakarsa.core.datastore

import kotlinx.coroutines.flow.Flow

interface AuthPreferences {
    fun getAccessToken(): Flow<String?>
    fun getRefreshToken(): Flow<String?>

    suspend fun saveTokens(accessToken: String, refreshToken: String)
    suspend fun clearTokens()
}