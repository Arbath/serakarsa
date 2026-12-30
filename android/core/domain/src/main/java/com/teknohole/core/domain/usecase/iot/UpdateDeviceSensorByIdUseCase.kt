package com.teknohole.core.domain.usecase.iot

import com.teknohole.core.domain.model.iot.request.UpdateDeviceSensorRequest
import com.teknohole.core.domain.repository.GlobalIotManagerRepository
import javax.inject.Inject

class UpdateDeviceSensorByIdUseCase @Inject constructor(
    private val repository: GlobalIotManagerRepository
) {
    suspend operator fun invoke(id: String, sensorId: String, request: UpdateDeviceSensorRequest) =
        repository.updateDeviceSensorById(id, sensorId, request)
}