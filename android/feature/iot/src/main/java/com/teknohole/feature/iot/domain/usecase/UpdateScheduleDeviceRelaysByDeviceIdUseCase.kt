package com.teknohole.feature.iot.domain.usecase

import com.teknohole.feature.iot.domain.model.request.UpdateScheduleDeviceRelaysRequest
import com.teknohole.feature.iot.domain.repository.IotRepository
import javax.inject.Inject

class UpdateScheduleDeviceRelaysByDeviceIdUseCase @Inject constructor(
    private val repository: IotRepository
) {
    suspend operator fun invoke(
        deviceId: String,
        id: String,
        request: UpdateScheduleDeviceRelaysRequest
    ) =
        repository.updateScheduleDeviceRelaysByDeviceId(deviceId, id, request)
}