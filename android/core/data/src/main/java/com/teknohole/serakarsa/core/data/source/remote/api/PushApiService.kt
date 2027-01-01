package com.teknohole.serakarsa.core.data.source.remote.api

import com.teknohole.serakarsa.core.data.source.remote.dto.push.CreateDeviceUserDto
import com.teknohole.serakarsa.core.data.source.remote.dto.push.DeviceUserDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface PushApiService {
    @GET("user/devices")
    suspend fun getDevices(): Response<BaseResponse<List<DeviceUserDto>>>

    @POST("user/devices")
    suspend fun registerDevice(
        @Body request: CreateDeviceUserDto
    ): Response<BaseResponse<DeviceUserDto>>

    @DELETE("user/device/{device_id}")
    suspend fun unregisterDevice(
        @Path("device_id") deviceId: String
    ): Response<Unit>
}