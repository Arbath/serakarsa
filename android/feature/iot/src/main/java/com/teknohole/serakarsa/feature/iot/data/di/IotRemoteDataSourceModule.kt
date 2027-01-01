package com.teknohole.serakarsa.feature.iot.data.di

import com.teknohole.serakarsa.feature.iot.data.source.remote.source.IotRemoteDataSource
import com.teknohole.serakarsa.feature.iot.data.source.remote.source.IotRemoteDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class IotRemoteDataSourceModule {
    @Binds
    @Singleton
    abstract fun bindIotRemoteDataSource(
        iotRemoteDataSourceImpl: IotRemoteDataSourceImpl
    ): IotRemoteDataSource
}