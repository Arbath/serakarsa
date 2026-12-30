package com.teknohole.core.data.di

import com.teknohole.core.data.repository.GlobalIotRepositoryImpl
import com.teknohole.core.data.repository.NotificationInboxRepositoryImpl
import com.teknohole.core.data.repository.PushRepositoryImpl
import com.teknohole.core.data.repository.SessionRepositoryImpl
import com.teknohole.core.data.repository.UserGlobalRepositoryImpl
import com.teknohole.core.domain.repository.GlobalIotManagerRepository
import com.teknohole.core.domain.repository.GlobalIotReadOnlyRepository
import com.teknohole.core.domain.repository.NotificationInboxRepository
import com.teknohole.core.domain.repository.PushRepository
import com.teknohole.core.domain.repository.SessionRepository
import com.teknohole.core.domain.repository.UserGlobalRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(authRepository: SessionRepositoryImpl): SessionRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(userRepository: UserGlobalRepositoryImpl): UserGlobalRepository

    @Binds
    @Singleton
    abstract fun bindIotDeviceReadOnlyRepository(iotDeviceRepositoryImpl: GlobalIotRepositoryImpl): GlobalIotReadOnlyRepository

    @Binds
    @Singleton
    abstract fun bindIotDeviceManagerRepository(iotDeviceRepositoryImpl: GlobalIotRepositoryImpl): GlobalIotManagerRepository

    @Binds
    @Singleton
    abstract fun bindPushRepository(pushRepositoryImpl: PushRepositoryImpl): PushRepository

    @Binds
    @Singleton
    abstract fun bindNotificationInboxRepository(
        notificationInboxRepositoryImpl: NotificationInboxRepositoryImpl
    ): NotificationInboxRepository
}
