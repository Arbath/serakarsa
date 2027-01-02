package com.teknohole.serakarsa

import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.teknohole.serakarsa.feature.auth.presentation.splash.SplashErrorContent
import com.teknohole.serakarsa.feature.auth.presentation.splash.SplashState
import com.teknohole.serakarsa.feature.auth.presentation.splash.SplashViewModel
import com.teknohole.serakarsa.core.data.push.IncomingPushNotification
import com.teknohole.serakarsa.core.data.push.PushDeliveryGuard
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.core.domain.repository.NotificationInboxRepository
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.navigation.AppNavHost
import com.teknohole.serakarsa.navigation.ExitAppHandler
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

    private val splashViewModel: SplashViewModel by viewModels()

    @Inject
    lateinit var inboxRepository: NotificationInboxRepository

    @Inject lateinit var delivery: PushDeliveryGuard
    @Inject lateinit var auth: AuthPreferences

    // Dimiliki Activity (bukan ViewModel) agar intent dari tray tetap terbaca
    // meski Activity sudah hidup ketika notifikasi diketuk.
    private val _notificationOpenRequest = MutableStateFlow<NotificationOpenRequest?>(null)
    val notificationOpenRequest: StateFlow<NotificationOpenRequest?> =
        _notificationOpenRequest.asStateFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        var readyToDraw = false
        splash.setKeepOnScreenCondition { !readyToDraw }
        val lightBars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        handleNotificationIntent(intent)

        setContent {
            SerakarsaTheme {
                val state = splashViewModel.uiState.collectAsState().value
                if (state != SplashState.Loading) {
                    // Register first so navigation and screen-specific handlers get Back first.
                    ExitAppHandler(onExit = { finish() })
                    when (state) {
                        is SplashState.Error -> SplashErrorContent(
                            message = state.message.asString(this@MainActivity),
                            isRetrying = state.isRetrying,
                            onRetry = splashViewModel::retry
                        )
                        else -> AppNavHost(
                            startAtHome = state == SplashState.GoToHome,
                            session = auth.session,
                            notificationOpenRequest = notificationOpenRequest,
                            onNotificationOpenHandled = { _notificationOpenRequest.value = null }
                        )
                    }
                    // Release the native splash only after the first destination is composed.
                    SideEffect { readyToDraw = true }
                }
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
            delivery.deliver(notification.category, data, data["push_source"]) { sessionId ->
                if (data["push_session"] != sessionId) return@deliver
                runCatching { inboxRepository.addNotification(notification) }
                _notificationOpenRequest.value = NotificationOpenRequest(
                    screen = notification.targetScreen,
                    notificationId = notification.id
                )
            }
        }
    }
}
