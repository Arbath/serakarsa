package com.teknohole.serakarsa.feature.auth.data.source.remote.api

import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.LoginRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.LoginResponseDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.RegisterRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.RegisterResponseDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.RequestOtpRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.ResetPasswordRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.VerifyOtpRequestDto
import com.teknohole.serakarsa.feature.auth.data.source.remote.dto.VerifyRegisterRequestDto
import com.teknohole.serakarsa.core.network.model.BaseResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<BaseResponse<LoginResponseDto>>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<BaseResponse<RegisterResponseDto>>

    @POST("auth/register/verify")
    suspend fun verifyRegistration(@Body request: VerifyRegisterRequestDto): Response<BaseResponse<LoginResponseDto>>

    @POST("auth/otp")
    suspend fun requestOtp(@Body request: RequestOtpRequestDto): Response<BaseResponse<Unit>>

    @POST("auth/otp/verify")
    suspend fun verifyOtp(@Body request: VerifyOtpRequestDto): Response<BaseResponse<Unit>>

    @POST("auth/reset-password/verify")
    suspend fun resetPassword(@Body request: ResetPasswordRequestDto): Response<BaseResponse<Unit>>
}