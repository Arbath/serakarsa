package com.teknohole.feature.iot.data.di

import com.teknohole.feature.iot.data.repository.IotRepositoryImpl
import com.teknohole.feature.iot.domain.repository.IotRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class IotRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindIotRepository(
        iotRepositoryImpl: IotRepositoryImpl
    ): IotRepository
}