package com.teknohole.core.domain.repository

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.core.domain.model.iot.IotDevice
import com.teknohole.core.domain.model.iot.IotDeviceSensor
import com.teknohole.core.domain.model.iot.request.ControlDeviceRelaysRequest
import com.teknohole.core.domain.model.iot.request.UpdateDeviceRequest
import com.teknohole.core.domain.model.iot.request.UpdateDeviceSensorRequest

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
}