package com.teknohole.serakarsa.core.data.source.remote.source

import com.teknohole.serakarsa.core.common.di.IoDispatcher
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.utils.safeApiCall
import com.teknohole.serakarsa.core.data.source.remote.api.PushApiService
import com.teknohole.serakarsa.core.data.source.remote.dto.push.CreateDeviceUserDto
import com.teknohole.serakarsa.core.data.source.remote.dto.push.DeviceUserDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

class PushRemoteDataSourceImpl @Inject constructor(
    private val apiService: PushApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : PushRemoteDataSource {

    override suspend fun getDevices(): Resource<BaseResponse<List<DeviceUserDto>>, NetworkError> =
        safeApiCall(ioDispatcher) { apiService.getDevices() }

    override suspend fun registerDevice(
        request: CreateDeviceUserDto
    ): Resource<BaseResponse<DeviceUserDto>, NetworkError> =
        safeApiCall(ioDispatcher) { apiService.registerDevice(request) }

    override suspend fun unregisterDevice(
        deviceId: String
    ): Resource<Unit, NetworkError> =
        safeApiCall(ioDispatcher) { apiService.unregisterDevice(deviceId) }
}