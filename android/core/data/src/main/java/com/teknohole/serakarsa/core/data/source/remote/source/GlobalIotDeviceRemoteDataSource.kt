package com.teknohole.serakarsa.core.data.source.remote.source

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.ControlDeviceRelaysRequestDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.DeviceResponseDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.DeviceSensorResponseDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.IotServiceActivationResponseDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.RelayResponseDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.UpdateDeviceRequestDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.UpdateDeviceSensorRequestDto
import com.teknohole.serakarsa.core.network.model.BaseResponse

interface GlobalIotDeviceRemoteDataSource {
    suspend fun getDevices(): Resource<BaseResponse<List<DeviceResponseDto>>, NetworkError>
    suspend fun getDeviceById(id: String): Resource<BaseResponse<DeviceResponseDto>, NetworkError>
    suspend fun checkIotServiceActivation(): Resource<BaseResponse<IotServiceActivationResponseDto>, NetworkError>
    suspend fun activateIotService(): Resource<BaseResponse<IotServiceActivationResponseDto>, NetworkError>
    suspend fun getDeviceSensors(id: String): Resource<BaseResponse<List<DeviceSensorResponseDto>>, NetworkError>
    suspend fun getDeviceRelaysByDeviceId(id: String): Resource<BaseResponse<List<RelayResponseDto>>, NetworkError>

    suspend fun updateDeviceById(
        id: String,
        requestDto: UpdateDeviceRequestDto
    ): Resource<BaseResponse<DeviceResponseDto>, NetworkError>

    suspend fun deleteDeviceById(
        id: String
    ): Resource<Unit, NetworkError>

    suspend fun updateDeviceSensorById(
        id: String, sensorId: String, requestDto: UpdateDeviceSensorRequestDto
    ): Resource<BaseResponse<DeviceSensorResponseDto>, NetworkError>

    suspend fun controlDeviceRelaysByDeviceId(
        id: String,
        request: ControlDeviceRelaysRequestDto
    ): Resource<BaseResponse<Unit>, NetworkError>
}