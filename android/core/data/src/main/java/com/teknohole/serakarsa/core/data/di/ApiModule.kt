package com.teknohole.serakarsa.core.data.di

import com.teknohole.serakarsa.core.data.source.remote.api.GlobalIotApiService
import com.teknohole.serakarsa.core.data.source.remote.api.NotificationApiService
import com.teknohole.serakarsa.core.data.source.remote.api.PushApiService
import com.teknohole.serakarsa.core.data.source.remote.api.SessionApiService
import com.teknohole.serakarsa.core.data.source.remote.api.UserApiService
import com.teknohole.serakarsa.core.network.di.MainRetrofitClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object ApiModule {
    @Provides
    @Singleton
    fun provideSessionApiService(@MainRetrofitClient retrofit: Retrofit): SessionApiService {
        return retrofit.create(SessionApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUserApiService(@MainRetrofitClient retrofit: Retrofit): UserApiService {
        return retrofit.create(UserApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideNotificationApiService(
        @MainRetrofitClient retrofit: Retrofit
    ): NotificationApiService {
        return retrofit.create(NotificationApiService::class.java)
    }

    @Provides
    @Singleton
    fun providePushApiService(@MainRetrofitClient retrofit: Retrofit): PushApiService {
        return retrofit.create(PushApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideIotDeviceApiService(
        @MainRetrofitClient retrofit: Retrofit
    ): GlobalIotApiService {
        return retrofit.create(GlobalIotApiService::class.java)
    }

}