package com.teknohole.serakarsa.feature.iot.data.di

import com.teknohole.serakarsa.feature.iot.data.source.remote.api.IotStreamingApi
import com.teknohole.serakarsa.feature.iot.data.source.remote.api.IotStreamingApiImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class IotNetworkModule {

    @Binds
    @Singleton
    abstract fun bindAiChatStreamingApi(
        impl: IotStreamingApiImpl
    ): IotStreamingApi


}

