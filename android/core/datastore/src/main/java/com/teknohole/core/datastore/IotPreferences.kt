package com.teknohole.core.datastore

import kotlinx.coroutines.flow.Flow

interface IotPreferences {
    fun getIotServiceStatus(): Flow<String?>

    suspend fun saveIotServiceStatus(status: String)
    suspend fun clearIotServiceStatus()
}