package com.teknohole.core.data.source.remote.source

import com.teknohole.core.common.di.IoDispatcher
import com.teknohole.core.common.error.NetworkError
import com.teknohole.core.common.result.Resource
import com.teknohole.core.common.utils.safeApiCall
import com.teknohole.core.data.source.remote.api.GlobalIotApiService
import com.teknohole.core.data.source.remote.dto.iot.ControlDeviceRelaysRequestDto
import com.teknohole.core.data.source.remote.dto.iot.DeviceResponseDto
import com.teknohole.core.data.source.remote.dto.iot.DeviceSensorResponseDto
import com.teknohole.core.data.source.remote.dto.iot.IotServiceActivationResponseDto
import com.teknohole.core.data.source.remote.dto.iot.RelayResponseDto
import com.teknohole.core.data.source.remote.dto.iot.UpdateDeviceRequestDto
import com.teknohole.core.data.source.remote.dto.iot.UpdateDeviceSensorRequestDto
import com.teknohole.network.model.BaseResponse
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

class GlobalIotDeviceRemoteDataSourceImpl @Inject constructor(
    private val apiService: GlobalIotApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : GlobalIotDeviceRemoteDataSource {
    override suspend fun getDevices(): Resource<BaseResponse<List<DeviceResponseDto>>, NetworkError> {
        return safeApiCall(ioDispatcher) {
            apiService.getDevices()
        }
    }

    override suspend fun getDeviceById(id: String): Resource<BaseResponse<DeviceResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) {
            apiService.getDeviceById(id)
        }
    }

    override suspend fun checkIotServiceActivation(): Resource<BaseResponse<IotServiceActivationResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.checkIotServiceActivation() }
    }

    override suspend fun activateIotService(): Resource<BaseResponse<IotServiceActivationResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.activateIotService() }
    }

    override suspend fun getDeviceSensors(id: String): Resource<BaseResponse<List<DeviceSensorResponseDto>>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.getDeviceSensors(id) }
    }

    override suspend fun getDeviceRelaysByDeviceId(id: String): Resource<BaseResponse<List<RelayResponseDto>>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.getDeviceRelaysByDeviceId(id) }
    }

    override suspend fun updateDeviceById(
        id: String,
        requestDto: UpdateDeviceRequestDto
    ): Resource<BaseResponse<DeviceResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.updateDeviceById(id, requestDto) }
    }

    override suspend fun deleteDeviceById(id: String): Resource<Unit, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.deleteDeviceById(id) }
    }

    override suspend fun updateDeviceSensorById(
        id: String,
        sensorId: String,
        requestDto: UpdateDeviceSensorRequestDto
    ): Resource<BaseResponse<DeviceSensorResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) {
            apiService.updateDeviceSensorById(
                id,
                sensorId,
                requestDto
            )
        }
    }

    override suspend fun controlDeviceRelaysByDeviceId(
        id: String,
        request: ControlDeviceRelaysRequestDto
    ): Resource<BaseResponse<Unit>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.controlDeviceRelaysByDeviceId(id, request) }
    }

}