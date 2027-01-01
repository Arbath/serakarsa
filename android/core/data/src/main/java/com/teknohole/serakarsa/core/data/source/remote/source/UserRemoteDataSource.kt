package com.teknohole.serakarsa.core.data.source.remote.source

import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.data.source.remote.dto.auth.UpdateProfileRequestDto
import com.teknohole.serakarsa.core.data.source.remote.dto.auth.UserResponseDto
import com.teknohole.serakarsa.core.network.model.BaseResponse

interface UserRemoteDataSource {
    suspend fun getUser(): Resource<BaseResponse<UserResponseDto>, NetworkError>

    suspend fun updateProfile(
        request: UpdateProfileRequestDto
    ): Resource<BaseResponse<UserResponseDto>, NetworkError>
}
