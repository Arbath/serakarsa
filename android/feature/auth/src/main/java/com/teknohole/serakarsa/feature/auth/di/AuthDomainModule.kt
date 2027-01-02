package com.teknohole.serakarsa.feature.auth.di

import com.teknohole.serakarsa.feature.auth.domain.repository.AuthRepository
import com.teknohole.serakarsa.feature.auth.domain.usecase.LoginUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.RegisterUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.RequestResetPassOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.ResendRegisterOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.ResetPasswordUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.VerifyRegisterOtpUseCase
import com.teknohole.serakarsa.feature.auth.domain.usecase.VerifyResetPassOtpUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
object AuthDomainModule {
    @Provides
    @ViewModelScoped
    fun provideLoginUseCase(
        repository: AuthRepository
    ): LoginUseCase {
        return LoginUseCase(repository)
    }

    @Provides
    @ViewModelScoped
    fun provideRegisterUseCase(
        repository: AuthRepository
    ): RegisterUseCase {
        return RegisterUseCase(repository)
    }

    @Provides
    @ViewModelScoped
    fun provideRequestResetPassOtpUseCase(
        repository: AuthRepository
    ): RequestResetPassOtpUseCase {
        return RequestResetPassOtpUseCase(repository)
    }

    @Provides
    @ViewModelScoped
    fun provideResendRegisterOtpUseCase(
        repository: AuthRepository
    ): ResendRegisterOtpUseCase {
        return ResendRegisterOtpUseCase(repository)
    }

    @Provides
    @ViewModelScoped
    fun provideResetPasswordUseCase(
        repository: AuthRepository
    ): ResetPasswordUseCase {
        return ResetPasswordUseCase(repository)
    }

    @Provides
    @ViewModelScoped
    fun provideVerifyRegisterOtpUseCase(
        repository: AuthRepository
    ): VerifyRegisterOtpUseCase {
        return VerifyRegisterOtpUseCase(repository)
    }

    @Provides
    @ViewModelScoped
    fun provideVerifyResetPassOtpUseCase(
        repository: AuthRepository
    ): VerifyResetPassOtpUseCase {
        return VerifyResetPassOtpUseCase(repository)
    }
}