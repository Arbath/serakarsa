package com.teknohole.serakarsa.core.data.repository

import android.os.Build
import com.teknohole.serakarsa.core.common.error.AuthError
import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.source.remote.dto.push.CreateDeviceUserDto
import com.teknohole.serakarsa.core.data.source.remote.source.PushRemoteDataSource
import com.teknohole.serakarsa.core.domain.repository.PushRepository
import com.teknohole.serakarsa.core.domain.repository.RegisteredDevice
import com.teknohole.serakarsa.core.domain.repository.UserDevice
import javax.inject.Inject

class PushRepositoryImpl @Inject constructor(
    private val remoteDataSource: PushRemoteDataSource
) : PushRepository {

    override suspend fun getUserDevices(): Resource<List<UserDevice>, Error> {
        return when (val result = remoteDataSource.getDevices()) {
            is Resource.Success -> {
                val baseResponse = result.data
                if (baseResponse.success) {
                    Resource.Success(
                        baseResponse.data.orEmpty().mapNotNull { dto ->
                            val id = dto.id ?: return@mapNotNull null
                            UserDevice(
                                id = id,
                                name = dto.name.orEmpty(),
                                platform = dto.platform.orEmpty(),
                                fcmToken = dto.fcmToken.orEmpty(),
                                updatedAt = dto.updatedAt
                            )
                        }
                    )
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(baseResponse.message ?: "Gagal memuat perangkat")
                    )
                }
            }

            is Resource.Error -> Resource.Error(mapError(result.error))
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun registerDevice(token: String): Resource<RegisteredDevice, Error> {
        val request = CreateDeviceUserDto(
            name = deviceName(),
            fcmToken = token,
            platform = "Android"
        )
        return when (val result = remoteDataSource.registerDevice(request)) {
            is Resource.Success -> {
                val baseResponse = result.data
                if (baseResponse.success) {
                    Resource.Success(RegisteredDevice(deviceId = baseResponse.data?.id))
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(baseResponse.message ?: "Gagal mendaftarkan perangkat")
                    )
                }
            }

            is Resource.Error -> Resource.Error(mapError(result.error))
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun unregisterDevice(deviceId: String): Resource<Unit, Error> {
        return when (val result = remoteDataSource.unregisterDevice(deviceId)) {
            is Resource.Success -> Resource.Success(Unit)
            is Resource.Error -> Resource.Error(mapError(result.error))
            Resource.Loading -> Resource.Loading
        }
    }

    private fun mapError(networkError: NetworkError): Error = when (networkError) {
        is NetworkError.Unauthorized -> AuthError.INVALID_CREDENTIAL
        else -> networkError
    }

    private fun deviceName(): String =
        Build.MODEL?.takeIf { it.isNotBlank() } ?: "Android"
}