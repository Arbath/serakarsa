package com.teknohole.serakarsa.feature.iot.data.source.remote.api

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.iot.data.source.remote.dto.SensorTelemetryEventDto
import kotlinx.coroutines.flow.Flow

interface IotStreamingApi {
    fun streamingIotSensorApiResponse(
        deviceId: String,
        sensorId: String
    ): Flow<Resource<SensorTelemetryEventDto, NetworkError>>
}