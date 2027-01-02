package com.teknohole.serakarsa.notification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.teknohole.serakarsa.core.datastore.PushPreferences
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import com.teknohole.serakarsa.R
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Menanyakan izin POST_NOTIFICATIONS sekali per instalasi. Penolakan tidak
 * mengubah alur aplikasi selain banner di layar Notifikasi.
 */
class NotificationPermissionRequester @Inject constructor(
    private val pushPreferences: PushPreferences
) {
    suspend fun shouldAsk(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        return !pushPreferences.isPermissionRequested() && !context.hasNotificationPermission()
    }

    suspend fun markAsked() = pushPreferences.setPermissionRequested(true)
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NotificationPermissionEntryPoint {
    fun notificationPermissionRequester(): NotificationPermissionRequester
}

private fun Context.entryPoint(): NotificationPermissionEntryPoint =
    EntryPointAccessors.fromApplication(applicationContext, NotificationPermissionEntryPoint::class.java)

fun Context.hasNotificationPermission(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

fun Context.areNotificationsEnabled(): Boolean =
    NotificationManagerCompat.from(this).areNotificationsEnabled()

/**
 * Menampilkan penjelasan singkat sekali setelah login, lalu meneruskan ke
 * [onRequestPermission] (launcher izin dimiliki pemanggil).
 */
@Composable
fun NotificationPermissionGate(
    onRequestPermission: () -> Unit
) {
    val context = LocalContext.current
    val requester = remember { runCatching { context.entryPoint().notificationPermissionRequester() }.getOrNull() }
    val scope = rememberCoroutineScope()
    var showExplainer by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (requester?.shouldAsk(context) == true) showExplainer = true
    }

    if (showExplainer) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.notif_permission_title)) },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.notif_permission_message),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showExplainer = false
                    scope.launch { requester?.markAsked() }
                    onRequestPermission()
                }) {
                    Text(stringResource(R.string.notif_permission_allow))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showExplainer = false
                    scope.launch { requester?.markAsked() }
                }) {
                    Text(stringResource(R.string.notif_permission_later))
                }
            }
        )
    }
}