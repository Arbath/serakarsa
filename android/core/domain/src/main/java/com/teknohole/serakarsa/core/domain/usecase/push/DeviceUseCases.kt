package com.teknohole.serakarsa.core.domain.usecase.push

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.datastore.PushPreferences
import com.teknohole.serakarsa.core.domain.repository.PushRepository
import com.teknohole.serakarsa.core.domain.repository.UserDevice
import javax.inject.Inject

class GetUserDevicesUseCase @Inject constructor(
    private val repository: PushRepository
) {
    suspend operator fun invoke(): Resource<List<UserDevice>, Error> = repository.getUserDevices()
}

/**
 * Menghapus device user. Bila device yang dihapus adalah perangkat ini sendiri,
 * state push lokal ikut dibersihkan karena token tidak lagi valid di server.
 */
class DeleteUserDeviceUseCase @Inject constructor(
    private val repository: PushRepository,
    private val pushPreferences: PushPreferences
) {
    suspend operator fun invoke(device: UserDevice): Resource<Unit, Error> =
        when (val result = repository.unregisterDevice(device.id)) {
            is Resource.Success -> {
                if (pushPreferences.getRegisteredDeviceId() == device.id) {
                    pushPreferences.saveRegisteredDeviceId(null)
                    pushPreferences.saveRegisteredToken(null)
                }
                Resource.Success(Unit)
            }

            is Resource.Error -> result
            Resource.Loading -> Resource.Loading
        }
}