package com.teknohole.serakarsa.feature.aichat.data.di

import com.teknohole.serakarsa.feature.aichat.data.repository.AiChatRepositoryImpl
import com.teknohole.serakarsa.feature.aichat.domain.repository.AiChatRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AiChatRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAiChatRepository(
        aiChatRepositoryImpl: AiChatRepositoryImpl
    ): AiChatRepository
}