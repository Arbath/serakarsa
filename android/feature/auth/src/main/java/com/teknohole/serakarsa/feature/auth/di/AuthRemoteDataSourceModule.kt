package com.teknohole.serakarsa.feature.auth.di

import com.teknohole.serakarsa.feature.auth.data.source.remote.source.AuthRemoteDataSource
import com.teknohole.serakarsa.feature.auth.data.source.remote.source.AuthRemoteDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthRemoteDataSourceModule {
    
    @Binds
    @Singleton
    abstract fun bindAuthRemoteDataSource(
        authRemoteDataSourceImpl: AuthRemoteDataSourceImpl
    ): AuthRemoteDataSource
}