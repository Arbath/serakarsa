package com.teknohole.serakarsa.notification

import com.teknohole.serakarsa.core.data.push.PushDeliveryGuard
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.teknohole.serakarsa.core.data.push.GlobalPushSync
import com.teknohole.serakarsa.core.data.push.IncomingPushNotification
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

    @Inject
    lateinit var delivery: PushDeliveryGuard

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        globalPushSync.syncInBackground()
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

        serviceScope.launch {
            delivery.deliver(notification.category, data, message.from) { sessionId ->
                val extras = data + mapOf(
                    "push_session" to sessionId,
                    "push_source" to message.from.orEmpty()
                )
                PushNotificationPresenter.show(
                    context = this@MyFirebaseMessagingService,
                    notification = notification,
                    requestedChannelId = message.notification?.channelId,
                    extras = extras
                )
                runCatching { inboxRepository.addNotification(notification) }
            }
        }
    }
}
