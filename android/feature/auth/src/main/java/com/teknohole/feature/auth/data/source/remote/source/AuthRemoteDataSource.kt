package com.teknohole.feature.auth.data.source.remote.source

import com.teknohole.core.common.error.NetworkError
import com.teknohole.core.common.result.Resource
import com.teknohole.feature.auth.data.source.remote.dto.LoginRequestDto
import com.teknohole.feature.auth.data.source.remote.dto.LoginResponseDto
import com.teknohole.feature.auth.data.source.remote.dto.RegisterRequestDto
import com.teknohole.feature.auth.data.source.remote.dto.RegisterResponseDto
import com.teknohole.feature.auth.data.source.remote.dto.RequestOtpRequestDto
import com.teknohole.feature.auth.data.source.remote.dto.ResetPasswordRequestDto
import com.teknohole.feature.auth.data.source.remote.dto.VerifyOtpRequestDto
import com.teknohole.network.model.BaseResponse

interface AuthRemoteDataSource {
    suspend fun login(request: LoginRequestDto): Resource<BaseResponse<LoginResponseDto>, NetworkError>
    suspend fun register(request: RegisterRequestDto): Resource<BaseResponse<RegisterResponseDto>, NetworkError>
    suspend fun requestOtp(request: RequestOtpRequestDto): Resource<BaseResponse<Unit>, NetworkError>
    suspend fun verifyOtp(request: VerifyOtpRequestDto): Resource<BaseResponse<Unit>, NetworkError>
    suspend fun resetPassword(request: ResetPasswordRequestDto): Resource<BaseResponse<Unit>, NetworkError>
}