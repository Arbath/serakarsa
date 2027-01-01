package com.teknohole.serakarsa.feature.iot.data.source.remote.api

import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.AddScheduleDeviceRelaysRequestDto
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.ScheduleDeviceRelaysResponseDto
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.UpdateScheduleDeviceRelaysRequestDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface IotApiService {

    //    device relay schedule api
    @GET("iot/device/{id}/relay/schedule")
    suspend fun getSchedulesDeviceRelaysByDeviceId(
        @Path("id") id: String
    ): Response<BaseResponse<List<ScheduleDeviceRelaysResponseDto>>>

    @POST("iot/device/{id}/relay/schedule")
    suspend fun addScheduleDeviceRelaysByDeviceId(
        @Path("id") id: String,
        @Body request: AddScheduleDeviceRelaysRequestDto
    ): Response<BaseResponse<ScheduleDeviceRelaysResponseDto>>

    @PATCH("iot/device/{deviceId}/relay/schedule/{id}")
    suspend fun updateScheduleDeviceRelaysByDeviceId(
        @Path("deviceId") deviceId: String,
        @Path("id") id: String,
        @Body request: UpdateScheduleDeviceRelaysRequestDto
    ): Response<BaseResponse<ScheduleDeviceRelaysResponseDto>>

    @DELETE("iot/device/{deviceId}/relay/schedule/{id}")
    suspend fun deleteScheduleDeviceRelaysByDeviceId(
        @Path("deviceId") deviceId: String,
        @Path("id") id: String,
    ): Response<Unit>
}