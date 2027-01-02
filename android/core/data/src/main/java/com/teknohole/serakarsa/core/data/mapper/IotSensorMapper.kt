package com.teknohole.serakarsa.core.data.mapper

import com.teknohole.serakarsa.core.data.source.remote.dto.iot.DeviceSensorResponseDto
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensor
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData
import com.teknohole.serakarsa.core.domain.model.iot.IotSensorModel

fun DeviceSensorResponseDto.toDomain(): IotDeviceSensor {
    val sensorModel = model.toIotSensorModel()
    return IotDeviceSensor(
        id = id,
        name = name,
        model = sensorModel,
        data = sensorData.toIotDeviceSensorData(sensorModel),
        deviceId = deviceId
    )
}

fun Map<String, Double>?.toIotDeviceSensorData(model: IotSensorModel): IotDeviceSensorData? {
    if (this.isNullOrEmpty()) return null

    return when (model) {
        IotSensorModel.DHT22 -> IotDeviceSensorData.IotSensorDataDHT22(
            temperature = this["temperature"] ?: 0.0,
            humidity = this["humidity"] ?: 0.0
        )

        else -> null
    }
}

fun String?.toIotSensorModel(): IotSensorModel {
    if (this.isNullOrBlank()) return IotSensorModel.UNKNOWN
    return IotSensorModel.entries.firstOrNull {
        it.value.equals(this, ignoreCase = true)
    } ?: IotSensorModel.UNKNOWN
}
