package com.teknohole.serakarsa.notification

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.teknohole.serakarsa.core.data.BuildConfig
import com.teknohole.serakarsa.core.data.push.GlobalPushSync
import com.teknohole.serakarsa.core.data.push.IncomingPushNotification
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import com.teknohole.serakarsa.core.domain.repository.NotificationInboxRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var inboxRepository: NotificationInboxRepository

    @Inject
    lateinit var globalPushSync: GlobalPushSync

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        if (BuildConfig.DEBUG) Log.d(TAG, "Token FCM baru: $token")
        globalPushSync.onNewTokenInBackground(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data

        // Pesan data-only diisi dari data; pesan berisi blok `notification` memakai
        // judul/isi dari sana sebagai fallback.
        val notification = IncomingPushNotification.fromMessageData(
            data = data,
            messageId = message.messageId,
            sentTime = message.sentTime,
            fallbackTitle = message.notification?.title,
            fallbackBody = message.notification?.body
        )

        PushNotificationPresenter.show(
            context = this,
            notification = notification,
            requestedChannelId = message.notification?.channelId,
            extras = data
        )

        serviceScope.launch {
            runCatching { inboxRepository.addNotification(notification) }
        }

        if (BuildConfig.DEBUG) {
            Log.d(
                TAG,
                "Pesan push diterima: kategori=${NotificationCategory.fromRaw(data[IncomingPushNotification.TYPE_KEY])}"
            )
        }
    }

    private companion object {
        const val TAG = "PushMessage"
    }
}