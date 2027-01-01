package com.teknohole.serakarsa.core.data.source.remote.api

import com.teknohole.serakarsa.core.data.source.remote.dto.auth.UpdateProfileRequestDto
import com.teknohole.serakarsa.core.data.source.remote.dto.auth.UserResponseDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH

interface UserApiService {
    @GET("user/me")
    suspend fun getUser(): Response<BaseResponse<UserResponseDto>>

    @GET("user/credit")
    suspend fun getCredit(): Response<BaseResponse<Int>>

    @PATCH("user/me")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequestDto
    ): Response<BaseResponse<UserResponseDto>>
}