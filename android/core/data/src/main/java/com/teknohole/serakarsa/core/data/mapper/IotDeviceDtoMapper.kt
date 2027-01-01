package com.teknohole.serakarsa.core.data.mapper

import com.teknohole.serakarsa.core.data.source.remote.dto.iot.ControlDeviceRelaysRequestDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.UpdateDeviceRequestDto
import com.teknohole.serakarsa.core.data.source.remote.dto.iot.UpdateDeviceSensorRequestDto
import com.teknohole.serakarsa.core.domain.model.iot.request.ControlDeviceRelaysRequest
import com.teknohole.serakarsa.core.domain.model.iot.request.UpdateDeviceRequest
import com.teknohole.serakarsa.core.domain.model.iot.request.UpdateDeviceSensorRequest

fun UpdateDeviceRequest.toDto(): UpdateDeviceRequestDto {
    return UpdateDeviceRequestDto(
        name = name
    )
}

fun ControlDeviceRelaysRequest.toDto(): ControlDeviceRelaysRequestDto {
    return ControlDeviceRelaysRequestDto(
        relay = relay,
        status = status.fromBooleanToStringRelayStatus()
    )
}

fun UpdateDeviceSensorRequest.toDto(): UpdateDeviceSensorRequestDto {
    return UpdateDeviceSensorRequestDto(
        name = name
    )
}