package com.teknohole.serakarsa.feature.account.data.repository

import com.teknohole.serakarsa.core.common.error.AuthError
import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.core.datastore.IotPreferences
import com.teknohole.serakarsa.core.domain.repository.SessionRepository
import com.teknohole.serakarsa.core.domain.repository.UserDevice
import com.teknohole.serakarsa.core.domain.repository.UserGlobalRepository
import com.teknohole.serakarsa.core.domain.usecase.push.DeleteUserDeviceUseCase
import com.teknohole.serakarsa.core.domain.usecase.push.GetUserDevicesUseCase
import com.teknohole.serakarsa.core.domain.usecase.push.UnregisterPushDeviceUseCase
import com.teknohole.serakarsa.feature.account.domain.repository.AccountRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class AccountRepositoryImpl @Inject constructor(
    private val authPreferences: AuthPreferences,
    private val iotPreferences: IotPreferences,
    private val sessionRepository: SessionRepository,
    private val userGlobalRepository: UserGlobalRepository,
    private val unregisterPushDeviceUseCase: UnregisterPushDeviceUseCase,
    private val getDevicesUseCase: GetUserDevicesUseCase,
    private val deleteUserDeviceUseCase: DeleteUserDeviceUseCase
) : AccountRepository {

    override suspend fun getDevices(): Resource<List<UserDevice>, Error> =
        getDevicesUseCase()

    override suspend fun deleteDevice(device: UserDevice): Resource<Unit, Error> =
        deleteUserDeviceUseCase(device)

    override suspend fun logout(): Resource<Unit, Error> {
        // Sesi kosong: tetap bersihkan push lokal (tanpa panggilan API, karena
// tidak ada auth) agar perangkat tidak menerima notifikasi user sebelumnya.
        val refreshToken = authPreferences.getRefreshToken().first()
            ?: run {
                unregisterPushDeviceUseCase()
                return Resource.Error(AuthError.INVALID_CREDENTIAL)
            }

        return when (val result = sessionRepository.logout(refreshToken)) {
            is Resource.Success -> {
                userGlobalRepository.clearUser()
                iotPreferences.clearIotServiceStatus()
                Resource.Success(Unit)
            }

            is Resource.Error -> result
            Resource.Loading -> Resource.Loading
        }
    }
}
