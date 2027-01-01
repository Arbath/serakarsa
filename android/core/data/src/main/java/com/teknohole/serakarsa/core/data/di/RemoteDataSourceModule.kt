package com.teknohole.serakarsa.core.data.di

import com.teknohole.serakarsa.core.data.source.remote.source.GlobalIotDeviceRemoteDataSource
import com.teknohole.serakarsa.core.data.source.remote.source.GlobalIotDeviceRemoteDataSourceImpl
import com.teknohole.serakarsa.core.data.source.remote.source.NotificationRemoteDataSource
import com.teknohole.serakarsa.core.data.source.remote.source.NotificationRemoteDataSourceImpl
import com.teknohole.serakarsa.core.data.source.remote.source.PushRemoteDataSource
import com.teknohole.serakarsa.core.data.source.remote.source.PushRemoteDataSourceImpl
import com.teknohole.serakarsa.core.data.source.remote.source.SessionRemoteDataSource
import com.teknohole.serakarsa.core.data.source.remote.source.SessionRemoteDataSourceImpl
import com.teknohole.serakarsa.core.data.source.remote.source.UserRemoteDataSource
import com.teknohole.serakarsa.core.data.source.remote.source.UserRemoteDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class RemoteDataSourceModule {
    @Binds
    @Singleton
    abstract fun bindUserRemoteDataSource(
        userRemoteDataSourceImpl: UserRemoteDataSourceImpl
    ): UserRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindSessionRemoteDataSource(
        sessionRemoteDataSourceImpl: SessionRemoteDataSourceImpl
    ): SessionRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindIotDeviceRemoteDataSource(
        iotDeviceRemoteDataSourceImpl: GlobalIotDeviceRemoteDataSourceImpl
    ): GlobalIotDeviceRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindPushRemoteDataSource(
        pushRemoteDataSourceImpl: PushRemoteDataSourceImpl
    ): PushRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindNotificationRemoteDataSource(
        notificationRemoteDataSourceImpl: NotificationRemoteDataSourceImpl
    ): NotificationRemoteDataSource
}
