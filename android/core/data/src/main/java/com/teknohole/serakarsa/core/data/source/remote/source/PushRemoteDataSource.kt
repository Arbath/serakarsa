package com.teknohole.serakarsa.core.data.source.remote.source

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.source.remote.dto.push.CreateDeviceUserDto
import com.teknohole.serakarsa.core.data.source.remote.dto.push.DeviceUserDto
import com.teknohole.serakarsa.core.network.model.BaseResponse

interface PushRemoteDataSource {
    suspend fun getDevices(): Resource<BaseResponse<List<DeviceUserDto>>, NetworkError>

    suspend fun registerDevice(
        request: CreateDeviceUserDto
    ): Resource<BaseResponse<DeviceUserDto>, NetworkError>

    suspend fun unregisterDevice(
        deviceId: String
    ): Resource<Unit, NetworkError>
}