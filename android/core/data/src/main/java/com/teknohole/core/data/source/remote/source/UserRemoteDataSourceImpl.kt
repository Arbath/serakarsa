package com.teknohole.core.data.source.remote.source

import com.teknohole.core.common.di.IoDispatcher
import com.teknohole.core.common.error.NetworkError
import com.teknohole.core.common.result.Resource
import com.teknohole.core.common.utils.safeApiCall
import com.teknohole.core.data.source.remote.api.UserApiService
import com.teknohole.core.data.source.remote.dto.auth.UpdateProfileRequestDto
import com.teknohole.core.data.source.remote.dto.auth.UserResponseDto
import com.teknohole.network.model.BaseResponse
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

class UserRemoteDataSourceImpl @Inject constructor(
    private val apiService: UserApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : UserRemoteDataSource {
    override suspend fun getUser(): Resource<BaseResponse<UserResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher, apiService::getUser)
    }

    override suspend fun updateProfile(
        request: UpdateProfileRequestDto
    ): Resource<BaseResponse<UserResponseDto>, NetworkError> {
        return safeApiCall(ioDispatcher) { apiService.updateProfile(request) }
    }
}
