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
        features = feature.mapNotNull {
            it.toIotDeviceFeature()
        },
    )
}


fun String?.toIotDeviceFeature(): IotDeviceFeature? {
    if (this.isNullOrEmpty()) return null

    return IotDeviceFeature.entries.firstOrNull {
        it.value.equals(this, ignoreCase = true)
    }
}

