package com.teknohole.serakarsa.feature.iot.data.source.remote.source

import com.teknohole.serakarsa.core.common.di.IoDispatcher
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.utils.safeApiCall
import com.teknohole.serakarsa.feature.iot.data.source.remote.api.IotApiService
import com.teknohole.serakarsa.feature.iot.data.source.remote.api.IotStreamingApi
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.AddScheduleDeviceRelaysRequestDto
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.ScheduleDeviceRelaysResponseDto
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.SensorTelemetryEventDto
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.UpdateScheduleDeviceRelaysRequestDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class IotRemoteDataSourceImpl @Inject constructor(
    private val apiService: IotApiService,
    private val streamingApi: IotStreamingApi,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : IotRemoteDataSource {

    override suspend fun getScheduleDeviceRelaysByDeviceId(id: String): Resource<BaseResponse<List<ScheduleDeviceRelaysResponseDto>>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.getSchedulesDeviceRelaysByDeviceId(id) }
    }

    override suspend fun addScheduleDeviceRelaysByDeviceId(
        id: String,
        requestDto: AddScheduleDeviceRelaysRequestDto
    ): Resource<BaseResponse<ScheduleDeviceRelaysResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) {
            apiService.addScheduleDeviceRelaysByDeviceId(
                id,
                requestDto
            )
        }
    }

    override suspend fun updateScheduleDeviceRelaysByDeviceId(
        deviceId: String,
        id: String,
        requestDto: UpdateScheduleDeviceRelaysRequestDto
    ): Resource<BaseResponse<ScheduleDeviceRelaysResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) {
            apiService.updateScheduleDeviceRelaysByDeviceId(
                deviceId,
                id,
                requestDto
            )
        }
    }

    override suspend fun deleteScheduleDeviceRelaysByDeviceId(
        deviceId: String,
        id: String
    ): Resource<Unit, NetworkError> {
        return safeApiCall(ioDispatcher) {
            apiService.deleteScheduleDeviceRelaysByDeviceId(
                deviceId = deviceId,
                id = id
            )
        }
    }

    override fun streamDeviceSensorResponse(
        deviceId: String,
        sensorId: String
    ): Flow<Resource<SensorTelemetryEventDto, NetworkError>> {
        return streamingApi.streamingIotSensorApiResponse(deviceId = deviceId, sensorId = sensorId)
    }
}