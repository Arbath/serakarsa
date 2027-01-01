package com.teknohole.serakarsa.core.data.mapper

import com.teknohole.serakarsa.core.data.source.remote.dto.iot.DeviceResponseDto
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceFeature

fun DeviceResponseDto.toDomain(): IotDevice {
    return IotDevice(
        id = id,
        name = name,
        serial = serial,
        model = model,
        features = feature.mapNotNull { it.toIotDeviceFeature() }.distinctBy { it.value }
    )
}

fun String?.toIotDeviceFeature(): IotDeviceFeature? {
    val name = this?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val key = name.lowercase().replace('-', '_').replace(' ', '_')
    return when (key) {
        "temperature", "temperature_sensor" -> IotDeviceFeature.TEMPERATURE
        "humidity", "humidity_sensor" -> IotDeviceFeature.HUMIDITY
        "relay", "relay_control" -> IotDeviceFeature.RELAY
        "telemetry" -> IotDeviceFeature.TELEMETRY
        else -> IotDeviceFeature(key, name)
    }
}
