package com.teknohole.serakarsa.core.data.repository

import com.teknohole.serakarsa.core.common.error.AuthError
import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.source.remote.dto.auth.SessionRequestDto
import com.teknohole.serakarsa.core.data.source.remote.source.SessionRemoteDataSource
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.core.domain.repository.SessionRepository
import javax.inject.Inject

class SessionRepositoryImpl @Inject constructor(
    private val remoteDatasource: SessionRemoteDataSource,
    private val authPreferences: AuthPreferences
) : SessionRepository {
    override suspend fun logout(
        refreshToken: String
    ): Resource<Unit, Error> {
        val request = SessionRequestDto(refreshToken)
        return when (val result = remoteDatasource.logout(request)) {
            is Resource.Success -> {
                authPreferences.clearTokens()
                Resource.Success(Unit)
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


}