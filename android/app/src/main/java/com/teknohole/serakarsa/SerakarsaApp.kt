package com.teknohole.serakarsa

import android.app.Application
import com.teknohole.serakarsa.core.common.di.ApplicationScope
import com.teknohole.serakarsa.core.data.bootstrap.PushSyncBootstrap
import com.teknohole.serakarsa.notification.PushNotificationChannels
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

@HiltAndroidApp
class SerakarsaApp : Application() {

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