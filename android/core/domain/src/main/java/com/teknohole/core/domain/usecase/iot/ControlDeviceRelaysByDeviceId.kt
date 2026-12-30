package com.teknohole.core.domain.usecase.iot

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.core.domain.model.iot.request.ControlDeviceRelaysRequest
import com.teknohole.core.domain.repository.GlobalIotManagerRepository
import javax.inject.Inject

class ControlDeviceRelaysByDeviceId @Inject constructor(
    private val repository: GlobalIotManagerRepository
) {
    suspend operator fun invoke(
        id: String,
        request: ControlDeviceRelaysRequest
    ): Resource<Unit, Error> {
        return repository.controlDeviceRelaysByDeviceId(id, request)
    }
}