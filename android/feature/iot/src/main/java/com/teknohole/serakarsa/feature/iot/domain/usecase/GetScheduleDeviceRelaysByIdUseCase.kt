package com.teknohole.serakarsa.feature.iot.domain.usecase

import com.teknohole.serakarsa.feature.iot.domain.repository.IotRepository
import javax.inject.Inject

class GetScheduleDeviceRelaysByIdUseCase @Inject constructor(
    private val repository: IotRepository
) {
    operator fun invoke(id: String, deviceId: String) =
        repository.getScheduleDeviceRelaysById(id, deviceId)
}