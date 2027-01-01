package com.teknohole.serakarsa.feature.auth.di

import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.feature.auth.data.repository.AuthRepositoryImpl
import com.teknohole.serakarsa.feature.auth.data.source.remote.api.AuthApiService
import com.teknohole.serakarsa.feature.auth.data.source.remote.source.AuthRemoteDataSource
import com.teknohole.serakarsa.feature.auth.domain.repository.AuthRepository
import com.teknohole.serakarsa.core.network.di.CleanRetrofitClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

//Fokus untuk menyediakan ( provide ) segala sesuatu yang berhubungan dengan data (API Service dan Repository).

@Module
@InstallIn(SingletonComponent::class)
object AuthDataModule {
    @Provides
    @Singleton
    fun provideAuthApiService(
        @CleanRetrofitClient retrofit: Retrofit
    ): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        authRemoteDataSource: AuthRemoteDataSource,
        authPreferences: AuthPreferences
    ): AuthRepository {
        return AuthRepositoryImpl(authRemoteDataSource, authPreferences)
    }
}

