package com.teknohole.serakarsa.feature.iot.domain.repository

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData
import com.teknohole.serakarsa.core.domain.model.iot.IotSensorModel
import com.teknohole.serakarsa.feature.iot.domain.model.IotRelaysSchedule
import com.teknohole.serakarsa.feature.iot.domain.model.request.AddScheduleDeviceRelaysRequest
import com.teknohole.serakarsa.feature.iot.domain.model.request.UpdateScheduleDeviceRelaysRequest
import kotlinx.coroutines.flow.Flow

interface IotRepository {
    suspend fun getScheduleDeviceRelaysByDeviceId(
        forceRefresh: Boolean = false,
        id: String
    ): Resource<List<IotRelaysSchedule>, Error>

    fun getScheduleDeviceRelaysById(
        id: String,
        deviceId: String
    ): Resource<IotRelaysSchedule, Error>

    suspend fun addScheduleDeviceRelaysByDeviceId(
        id: String, request: AddScheduleDeviceRelaysRequest
    ): Resource<IotRelaysSchedule, Error>

    suspend fun updateScheduleDeviceRelaysByDeviceId(
        deviceId: String, id: String, request: UpdateScheduleDeviceRelaysRequest
    ): Resource<IotRelaysSchedule, Error>

    suspend fun deleteScheduleDeviceRelaysByDeviceId(
        deviceId: String, id: String
    ): Resource<Unit, Error>

    fun clearScheduleCache(
        deviceId: String
    )

    fun streamDeviceSensorResponse(
        deviceId: String,
        sensorId: String,
        sensorModel: IotSensorModel
    ): Flow<Resource<IotDeviceSensorData, Error>>
}