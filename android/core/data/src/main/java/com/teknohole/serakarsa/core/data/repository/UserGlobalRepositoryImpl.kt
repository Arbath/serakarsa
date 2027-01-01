package com.teknohole.serakarsa.core.data.repository

import com.teknohole.serakarsa.core.common.error.AuthError
import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.mapper.toDomain
import com.teknohole.serakarsa.core.data.mapper.toDto
import com.teknohole.serakarsa.core.data.source.remote.source.UserRemoteDataSource
import com.teknohole.serakarsa.core.domain.model.UpdateProfileRequest
import com.teknohole.serakarsa.core.domain.model.User
import com.teknohole.serakarsa.core.domain.repository.UserGlobalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserGlobalRepositoryImpl @Inject constructor(
    private val remoteDataSource: UserRemoteDataSource
) : UserGlobalRepository {

    private val _userState = MutableStateFlow<Resource<User, Error>?>(null)
    override val userState: StateFlow<Resource<User, Error>?> = _userState.asStateFlow()

    override suspend fun getUser() {
        when (val result = remoteDataSource.getUser()) {
            is Resource.Success -> {
                val baseResponse = result.data
                val userDto = baseResponse.data
                if (baseResponse.success && userDto != null) {
                    val userDomain = userDto.toDomain()
                    _userState.update { Resource.Success(userDomain) }
                } else {
                    _userState.update {
                        Resource.Error(
                            NetworkError.ApiMessage(
                                baseResponse.message ?: "Gagal memuat data"
                            )
                        )
                    }
                }
            }

            is Resource.Error -> {
                val domainError: Error = when (result.error) {
                    is NetworkError.Unauthorized -> AuthError.INVALID_CREDENTIAL
                    else -> result.error
                }

                _userState.update {
                    Resource.Error(domainError)
                }
            }

            Resource.Loading -> _userState.update { Resource.Loading }
        }
    }


    override suspend fun getCredit() {
        TODO("Not yet implemented")
    }

    override suspend fun updateUser(
        request: UpdateProfileRequest
    ): Resource<User, Error> {
        return when (val result = remoteDataSource.updateProfile(request.toDto())) {
            is Resource.Success -> {
                val baseResponse = result.data
                val userDto = baseResponse.data
                if (baseResponse.success && userDto != null) {
                    val userDomain = userDto.toDomain()
                    _userState.update { Resource.Success(userDomain) }
                    Resource.Success(userDomain)
                } else {
                    Resource.Error(
                        NetworkError.ApiMessage(
                            baseResponse.message ?: "Gagal memperbarui profil"
                        )
                    )
                }
            }

            is Resource.Error -> {
                val domainError: Error = when (result.error) {
                    is NetworkError.Unauthorized -> AuthError.INVALID_CREDENTIAL
                    else -> result.error
                }
                Resource.Error(domainError)
            }

            Resource.Loading -> Resource.Loading
        }
    }

    override fun clearUser() {
        _userState.update { null }
    }
}