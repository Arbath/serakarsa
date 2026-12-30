package com.teknohole.core.domain.usecase.iot

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.core.domain.model.iot.IotDevice
import com.teknohole.core.domain.repository.GlobalIotReadOnlyRepository
import javax.inject.Inject

class GetDevicesUseCase @Inject constructor(
    private val repository: GlobalIotReadOnlyRepository
) {
    suspend operator fun invoke(forceRefresh: Boolean): Resource<List<IotDevice>, Error> {
        return repository.getDevices(forceRefresh)
    }
}