package com.teknohole.serakarsa.feature.aichat.data.di

import com.teknohole.serakarsa.feature.aichat.data.source.remote.api.AiChatStreamingApi
import com.teknohole.serakarsa.feature.aichat.data.source.remote.api.AiChatStreamingApiImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AiChatNetworkModule {

    @Binds
    @Singleton
    abstract fun bindAiChatStreamingApi(
        impl: AiChatStreamingApiImpl
    ): AiChatStreamingApi


}

