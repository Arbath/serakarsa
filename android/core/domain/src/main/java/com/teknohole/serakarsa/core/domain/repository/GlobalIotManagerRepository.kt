package com.teknohole.serakarsa.core.domain.repository

import com.teknohole.serakarsa.core.domain.model.iot.IotRelay

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensor
import com.teknohole.serakarsa.core.domain.model.iot.request.ControlDeviceRelaysRequest
import com.teknohole.serakarsa.core.domain.model.iot.request.UpdateDeviceRequest
import com.teknohole.serakarsa.core.domain.model.iot.request.UpdateDeviceSensorRequest

interface GlobalIotManagerRepository {
    suspend fun updateDeviceById(
        id: String,
        request: UpdateDeviceRequest
    ): Resource<IotDevice, Error>


    suspend fun deleteDeviceById(id: String): Resource<Unit, Error>

    suspend fun controlDeviceRelaysByDeviceId(
        id: String,
        request: ControlDeviceRelaysRequest
    ): Resource<Unit, Error>

    suspend fun updateDeviceSensorById(
        deviceId: String, sensorId: String, request: UpdateDeviceSensorRequest
    ): Resource<IotDeviceSensor, Error>

    suspend fun getRelay(
        id: String, relayId: String
    ): Resource<IotRelay, Error>

    suspend fun updateRelay(
        id: String, relayId: String, changes: Map<String, String>
    ): Resource<IotRelay, Error>
}
