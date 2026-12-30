package com.teknohole.core.data.mapper

import com.teknohole.core.data.source.remote.dto.iot.IotServiceActivationResponseDto
import com.teknohole.core.domain.model.ServiceStatus

fun IotServiceActivationResponseDto.toServiceStatus(): ServiceStatus {
    return ServiceStatus.entries.first {
        it.value.equals(status, ignoreCase = true)
    }
}

fun String.toServiceStatus(): ServiceStatus {
    return ServiceStatus.entries.first {
        it.value.equals(this, ignoreCase = true)
    }
}