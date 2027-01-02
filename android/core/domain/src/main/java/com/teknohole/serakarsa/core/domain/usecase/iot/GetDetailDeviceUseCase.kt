package com.teknohole.serakarsa.core.domain.usecase.iot

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.iot.IotDevice
import com.teknohole.serakarsa.core.domain.repository.GlobalIotReadOnlyRepository
import javax.inject.Inject

class GetDetailDeviceUseCase @Inject constructor(
    private val repository: GlobalIotReadOnlyRepository
) {
    suspend operator fun invoke(forceRefresh: Boolean, id: String): Resource<IotDevice, Error> {
        return repository.getDeviceById(forceRefresh, id)
    }
}