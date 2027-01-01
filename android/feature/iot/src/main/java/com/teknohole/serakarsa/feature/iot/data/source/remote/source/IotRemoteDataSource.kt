package com.teknohole.serakarsa.feature.iot.data.source.remote.source

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.AddScheduleDeviceRelaysRequestDto
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.ScheduleDeviceRelaysResponseDto
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.SensorTelemetryEventDto
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.UpdateScheduleDeviceRelaysRequestDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import kotlinx.coroutines.flow.Flow

interface IotRemoteDataSource {
    suspend fun getScheduleDeviceRelaysByDeviceId(
        id: String
    ): Resource<BaseResponse<List<ScheduleDeviceRelaysResponseDto>>, NetworkError>

    suspend fun addScheduleDeviceRelaysByDeviceId(
        id: String, requestDto: AddScheduleDeviceRelaysRequestDto
    ): Resource<BaseResponse<ScheduleDeviceRelaysResponseDto>, NetworkError>

    suspend fun updateScheduleDeviceRelaysByDeviceId(
        deviceId: String, id: String, requestDto: UpdateScheduleDeviceRelaysRequestDto
    ): Resource<BaseResponse<ScheduleDeviceRelaysResponseDto>, NetworkError>

    suspend fun deleteScheduleDeviceRelaysByDeviceId(
        deviceId: String, id: String
    ): Resource<Unit, NetworkError>

    fun streamDeviceSensorResponse(
        deviceId: String,
        sensorId: String
    ): Flow<Resource<SensorTelemetryEventDto, NetworkError>>
}