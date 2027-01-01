package com.teknohole.serakarsa.core.data.di

import com.google.android.gms.common.GoogleApiAvailability
import com.teknohole.serakarsa.core.data.source.push.FirebasePushMessagingGateway
import com.teknohole.serakarsa.core.domain.gateway.PushMessagingGateway
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PushModule {

    @Binds
    @Singleton
    abstract fun bindPushMessagingGateway(
        gateway: FirebasePushMessagingGateway
    ): PushMessagingGateway

    companion object {
        @Provides
        @Singleton
        fun provideGoogleApiAvailability(): GoogleApiAvailability = GoogleApiAvailability.getInstance()
    }
}