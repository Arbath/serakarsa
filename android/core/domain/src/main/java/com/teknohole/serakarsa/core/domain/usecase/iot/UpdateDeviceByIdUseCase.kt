package com.teknohole.serakarsa.core.domain.usecase.iot

import com.teknohole.serakarsa.core.domain.model.iot.request.UpdateDeviceRequest
import com.teknohole.serakarsa.core.domain.repository.GlobalIotManagerRepository
import javax.inject.Inject

class UpdateDeviceByIdUseCase @Inject constructor(
    private val repository: GlobalIotManagerRepository
) {
    suspend operator fun invoke(id: String, request: UpdateDeviceRequest) =
        repository.updateDeviceById(id, request)

}