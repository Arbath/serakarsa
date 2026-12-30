package com.teknohole.core.data.source.remote.source

import com.teknohole.core.common.error.NetworkError
import com.teknohole.core.common.result.Resource
import com.teknohole.core.data.source.remote.dto.auth.UpdateProfileRequestDto
import com.teknohole.core.data.source.remote.dto.auth.UserResponseDto
import com.teknohole.network.model.BaseResponse

interface UserRemoteDataSource {
    suspend fun getUser(): Resource<BaseResponse<UserResponseDto>, NetworkError>

    suspend fun updateProfile(
        request: UpdateProfileRequestDto
    ): Resource<BaseResponse<UserResponseDto>, NetworkError>
}
