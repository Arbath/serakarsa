package com.teknohole.serakarsa.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.teknohole.serakarsa.core.datastore.PushPreferences
import com.teknohole.serakarsa.core.domain.usecase.push.ObserveUnreadNotificationCountUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NavigationStateEntryPoint {
    fun observeUnreadNotificationCountUseCase(): ObserveUnreadNotificationCountUseCase
    fun pushPreferences(): PushPreferences
}

private fun provideEntryPoint(context: android.content.Context): NavigationStateEntryPoint =
    EntryPointAccessors.fromApplication(
        context.applicationContext,
        NavigationStateEntryPoint::class.java
    )

/** Jumlah notifikasi belum dibaca untuk badge di ketiga tab. */
@Composable
fun rememberUnreadNotificationCount(): State<Int> {
    val context = LocalContext.current
    val entryPoint = remember(context) { provideEntryPoint(context) }
    val flow = remember(entryPoint) {
        entryPoint.observeUnreadNotificationCountUseCase().invoke()
    }
    return flow.collectAsState(initial = 0)
}

/** device_id perangkat ini (hasil registrasi terakhir), dipakai menandai "Perangkat ini". */
@Composable
fun rememberRegisteredDeviceId(): String? {
    val context = LocalContext.current
    val state = remember(context) { mutableStateOf<String?>(null) }

    LaunchedEffect(context) {
        state.value = provideEntryPoint(context).pushPreferences().getRegisteredDeviceId()
    }
    return state.value
}