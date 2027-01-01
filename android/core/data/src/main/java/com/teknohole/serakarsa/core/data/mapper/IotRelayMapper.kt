package com.teknohole.serakarsa.core.data.mapper

import com.teknohole.serakarsa.core.data.source.remote.dto.iot.RelayResponseDto
import com.teknohole.serakarsa.core.domain.model.iot.IotRelay

fun RelayResponseDto.toDomain(): IotRelay {
    return IotRelay(
        id = id,
        relay = relay,
        name = name,
        description = description.orEmpty(),
        status = status.fromStringStatusToBoolean(),
        deviceId = deviceId,
        lastOnlineAt = lastOnlineAt,
        lastOfflineAt = lastOfflineAt,
        updatedAt = updatedAt,
    )
}

fun String?.fromStringStatusToBoolean(): Boolean {
    return when (this) {
        "ON" -> true
        "OFF" -> false
        else -> false
    }
}

fun Boolean.fromBooleanToStringRelayStatus(): String {
    return if (this) "ON" else "OFF"
}