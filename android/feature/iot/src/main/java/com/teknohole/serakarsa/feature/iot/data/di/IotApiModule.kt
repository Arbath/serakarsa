package com.teknohole.serakarsa.feature.iot.data.di

import com.teknohole.serakarsa.feature.iot.data.source.remote.api.IotApiService
import com.teknohole.serakarsa.core.network.di.MainRetrofitClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object IotApiModule {
    @Provides
    @Singleton
    fun provideIotApiService(@MainRetrofitClient retrofit: Retrofit): IotApiService {
        return retrofit.create(IotApiService::class.java)
    }
}