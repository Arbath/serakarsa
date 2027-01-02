package com.teknohole.serakarsa.feature.iot.domain.usecase

import com.teknohole.serakarsa.feature.iot.domain.repository.IotRepository
import javax.inject.Inject

class GetScheduleDeviceRelaysByDeviceIdUseCase @Inject constructor(
    private val repository: IotRepository
) {
    suspend operator fun invoke(forceRefresh: Boolean = false, id: String) =
        repository.getScheduleDeviceRelaysByDeviceId(forceRefresh, id)
}