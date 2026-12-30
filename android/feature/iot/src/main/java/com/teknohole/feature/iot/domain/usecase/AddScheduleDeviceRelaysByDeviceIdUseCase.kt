package com.teknohole.feature.iot.domain.usecase

import com.teknohole.feature.iot.domain.model.request.AddScheduleDeviceRelaysRequest
import com.teknohole.feature.iot.domain.repository.IotRepository
import javax.inject.Inject

class AddScheduleDeviceRelaysByDeviceIdUseCase @Inject constructor(
    private val repository: IotRepository
) {
    suspend operator fun invoke(deviceId: String, request: AddScheduleDeviceRelaysRequest) =
        repository.addScheduleDeviceRelaysByDeviceId(deviceId, request)
}