package com.teknohole.serakarsa.core.network.source.remote

import com.teknohole.serakarsa.core.network.model.BaseResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface RefreshApiService {
    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequestDto): Response<BaseResponse<RefreshTokenResponseDto>>
}