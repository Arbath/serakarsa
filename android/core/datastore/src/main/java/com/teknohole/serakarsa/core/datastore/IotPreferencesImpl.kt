package com.teknohole.serakarsa.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "iot_preferences")

class IotPreferencesImpl(private val context: Context) : IotPreferences {
    private object PreferencesKeys {
        val IOT_SERVICE_STATUS = stringPreferencesKey("iot_service_status")
    }

    override fun getIotServiceStatus(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[PreferencesKeys.IOT_SERVICE_STATUS]
        }
    }

    override suspend fun saveIotServiceStatus(status: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IOT_SERVICE_STATUS] = status
        }
    }

    override suspend fun clearIotServiceStatus() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}