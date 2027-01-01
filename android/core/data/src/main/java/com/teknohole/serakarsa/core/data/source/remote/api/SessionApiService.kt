package com.teknohole.serakarsa.core.data.source.remote.api

import com.teknohole.serakarsa.core.data.source.remote.dto.auth.SessionRequestDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST


interface SessionApiService {
    @POST("auth/logout")
    suspend fun logout(@Body request: SessionRequestDto): Response<BaseResponse<Unit>>
}

