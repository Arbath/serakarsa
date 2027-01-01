package com.teknohole.serakarsa.feature.aichat.data.di

import com.teknohole.serakarsa.feature.aichat.data.source.remote.api.AiChatApiService
import com.teknohole.serakarsa.core.network.di.MainRetrofitClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiChatApiModule {

    @Provides
    @Singleton
    fun bindAiChatApiService(
        @MainRetrofitClient retrofit: Retrofit
    ): AiChatApiService {
        return retrofit.create(AiChatApiService::class.java)
    }
}