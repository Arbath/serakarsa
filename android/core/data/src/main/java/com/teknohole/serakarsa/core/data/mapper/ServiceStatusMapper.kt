package com.teknohole.serakarsa.core.data.mapper

import com.teknohole.serakarsa.core.data.source.remote.dto.iot.IotServiceActivationResponseDto
import com.teknohole.serakarsa.core.domain.model.ServiceStatus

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