package com.teknohole.serakarsa.feature.iot.domain.usecase

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData
import com.teknohole.serakarsa.core.domain.model.iot.IotSensorModel
import com.teknohole.serakarsa.feature.iot.domain.repository.IotRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StreamDeviceSensorUseCase @Inject constructor(
    private val repository: IotRepository
) {
    operator fun invoke(
        deviceId: String,
        sensorId: String,
        sensorModel: IotSensorModel
    ): Flow<Resource<IotDeviceSensorData, Error>> =
        repository.streamDeviceSensorResponse(
            deviceId = deviceId,
            sensorId = sensorId,
            sensorModel = sensorModel
        )
}