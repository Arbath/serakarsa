package com.teknohole.feature.iot.data.source.remote.api

import com.teknohole.core.common.error.NetworkError
import com.teknohole.core.common.result.Resource
import com.teknohole.feature.iot.data.source.remote.dto.SensorTelemetryEventDto
import kotlinx.coroutines.flow.Flow

interface IotStreamingApi {
    fun streamingIotSensorApiResponse(
        deviceId: String,
        sensorId: String
    ): Flow<Resource<SensorTelemetryEventDto, NetworkError>>
}