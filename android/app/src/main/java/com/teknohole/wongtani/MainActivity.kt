package com.teknohole.serakarsa

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.teknohole.core.data.push.IncomingPushNotification
import com.teknohole.core.domain.repository.NotificationInboxRepository
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.serakarsa.navigation.AppNavHost
import com.teknohole.serakarsa.navigation.NotificationOpenRequest
import com.teknohole.serakarsa.notification.PushNotificationIntent.EXTRA_FROM_NOTIFICATION
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint // tells hilt to inject dependencies
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var inboxRepository: NotificationInboxRepository

    // Dimiliki Activity (bukan ViewModel) agar intent dari tray tetap terbaca
    // meski Activity sudah hidup ketika notifikasi diketuk.
    private val _notificationOpenRequest = MutableStateFlow<NotificationOpenRequest?>(null)
    val notificationOpenRequest: StateFlow<NotificationOpenRequest?> =
        _notificationOpenRequest.asStateFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)

        setContent {
            MyTeknoholeTheme {
                AppNavHost(
                    notificationOpenRequest = notificationOpenRequest,
                    onNotificationOpenHandled = { _notificationOpenRequest.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    /**
     * Payload `notification` yang diterima saat aplikasi di background langsung
     * ditampilkan sistem (tanpa `onMessageReceived`), jadi inbox diisi saat intent
     * tray dibuka. Dedup ditangani repository.
     */
    private fun handleNotificationIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_FROM_NOTIFICATION, false) != true) return

        val extras = intent.extras ?: return
        val data = extras.keySet()
            .filter { key -> key != EXTRA_FROM_NOTIFICATION }
            .associateWith { key -> extras.getString(key).orEmpty() }

        val notification = IncomingPushNotification.fromMessageData(
            data = data,
            messageId = extras.getString(IncomingPushNotification.MESSAGE_ID_KEY),
            sentTime = null
        )

        lifecycleScope.launch {
            runCatching { inboxRepository.addNotification(notification) }
        }

        _notificationOpenRequest.value = NotificationOpenRequest(
            screen = notification.targetScreen,
            notificationId = notification.id
        )
    }
}