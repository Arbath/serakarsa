package com.teknohole.serakarsa.feature.iot.domain.usecase

import com.teknohole.serakarsa.feature.iot.domain.repository.IotRepository
import javax.inject.Inject

class DeleteScheduleDeviceRelaysByDeviceIdUseCase @Inject constructor(
    private val repository: IotRepository
) {
    suspend operator fun invoke(
        deviceId: String,
        id: String,
    ) = repository.deleteScheduleDeviceRelaysByDeviceId(deviceId, id)
}