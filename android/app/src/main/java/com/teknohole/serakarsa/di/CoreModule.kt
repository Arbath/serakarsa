package com.teknohole.serakarsa.di

import android.content.Context
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.core.datastore.AuthPreferencesImpl
import com.teknohole.serakarsa.core.datastore.IotPreferences
import com.teknohole.serakarsa.core.datastore.IotPreferencesImpl
import com.teknohole.serakarsa.core.datastore.NotificationInboxPreferences
import com.teknohole.serakarsa.core.datastore.NotificationInboxPreferencesImpl
import com.teknohole.serakarsa.core.datastore.PushPreferences
import com.teknohole.serakarsa.core.datastore.PushPreferencesImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class) // object ini live as long as application
object CoreModule {

    @Provides
    @Singleton
    fun provideAuthPreferences(@ApplicationContext context: Context): AuthPreferences =
        AuthPreferencesImpl(context)

    @Provides
    @Singleton
    fun provideIotPreferences(@ApplicationContext context: Context): IotPreferences =
        IotPreferencesImpl(context)

    @Provides
    @Singleton
    fun providePushPreferences(@ApplicationContext context: Context): PushPreferences =
        PushPreferencesImpl(context)

    @Provides
    @Singleton
    fun provideNotificationInboxPreferences(
        @ApplicationContext context: Context
    ): NotificationInboxPreferences = NotificationInboxPreferencesImpl(context)

}