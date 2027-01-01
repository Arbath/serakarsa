package com.teknohole.serakarsa.feature.aichat.data.di

import com.teknohole.serakarsa.feature.aichat.data.source.remote.source.AiChatRemoteDataSource
import com.teknohole.serakarsa.feature.aichat.data.source.remote.source.AiChatRemoteDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AiChatRemoteDataSourceModule {

    @Binds
    @Singleton
    abstract fun bindAiChatRemoteDataSource(
        remoteDataSourceImpl: AiChatRemoteDataSourceImpl
    ): AiChatRemoteDataSource
}