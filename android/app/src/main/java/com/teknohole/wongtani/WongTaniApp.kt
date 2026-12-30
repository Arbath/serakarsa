package com.teknohole.wongtani

import android.app.Application
import com.teknohole.core.common.di.ApplicationScope
import com.teknohole.core.data.bootstrap.PushSyncBootstrap
import com.teknohole.wongtani.notification.PushNotificationChannels
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

@HiltAndroidApp
class WongTaniApp : Application() {

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    @Inject
    lateinit var pushSyncBootstrap: PushSyncBootstrap

    override fun onCreate() {
        super.onCreate()
        PushNotificationChannels.ensureCreated(this)
        pushSyncBootstrap.onAppStart(applicationScope)
    }
}