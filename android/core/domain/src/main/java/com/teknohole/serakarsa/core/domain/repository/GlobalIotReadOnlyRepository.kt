package com.teknohole.serakarsa.core.domain.repository

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.ServiceStatus
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensor
import com.teknohole.serakarsa.core.domain.model.iot.IotRelay

interface GlobalIotReadOnlyRepository {
    suspend fun getDevices(forceRefresh: Boolean = false): Resource<List<IotDevice>, Error>
    suspend fun getDeviceById(forceRefresh: Boolean = false, id: String): Resource<IotDevice, Error>
    suspend fun checkIotServiceStatus(): Resource<ServiceStatus, Error>
    suspend fun activateIotService(): Resource<ServiceStatus, Error>
    suspend fun getDeviceSensors(
        forceRefresh: Boolean = false,
        id: String
    ): Resource<List<IotDeviceSensor>, Error>

    suspend fun getDeviceRelaysByDeviceId(
        forceRefresh: Boolean = false,
        id: String
    ): Resource<List<IotRelay>, Error>
}