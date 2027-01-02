package com.teknohole.serakarsa.core.data.source.remote.api

import com.teknohole.serakarsa.core.data.source.remote.dto.iot.ControlDeviceRelaysRequestDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.DeviceResponseDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.DeviceSensorResponseDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.RelayResponseDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.UpdateDeviceRequestDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.UpdateDeviceSensorRequestDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface GlobalIotApiService {
    @GET("iot/device")
    suspend fun getDevices(): Response<BaseResponse<List<DeviceResponseDto>>>

    @GET("iot/device/{id}")
    suspend fun getDeviceById(@Path("id") id: String): Response<BaseResponse<DeviceResponseDto>>

    @GET("iot/device/{id}/sensor")
    suspend fun getDeviceSensors(@Path("id") id: String): Response<BaseResponse<List<DeviceSensorResponseDto>>>

    @GET("iot/device/{id}/relay")
    suspend fun getDeviceRelaysByDeviceId(@Path("id") id: String): Response<BaseResponse<List<RelayResponseDto>>>

    @PATCH("iot/device/{id}")
    suspend fun updateDeviceById(
        @Path("id") id: String,
        @Body request: UpdateDeviceRequestDto
    ): Response<BaseResponse<DeviceResponseDto>>

    @DELETE("iot/device/{id}")
    suspend fun deleteDeviceById(@Path("id") id: String): Response<Unit>

    @PATCH("iot/device/{id}/sensor/{sensorId}")
    suspend fun updateDeviceSensorById(
        @Path("id") id: String,
        @Path("sensorId") sensorId: String,
        @Body requestDto: UpdateDeviceSensorRequestDto
    ): Response<BaseResponse<DeviceSensorResponseDto>>

    @POST("iot/device/{id}/relay/command")
    suspend fun controlDeviceRelaysByDeviceId(
        @Path("id") id: String,
        @Body request: ControlDeviceRelaysRequestDto
    ): Response<BaseResponse<Unit>>


    @GET("iot/device/{id}/relay/{relayId}")
    suspend fun getRelay(
        @Path("id") id: String, @Path("relayId") relayId: String
    ): Response<BaseResponse<RelayResponseDto>>

    @PATCH("iot/device/{id}/relay/{relayId}")
    suspend fun updateRelay(
        @Path("id") id: String, @Path("relayId") relayId: String,
        @Body changes: Map<String, String>
    ): Response<BaseResponse<RelayResponseDto>>
}
