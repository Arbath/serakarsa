package com.teknohole.serakarsa.feature.notification.presentation.notification

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment

private const val ExitDurationMillis = 260

@Composable
internal fun NotificationExit(
    visible: Boolean,
    onFinished: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val finish = rememberUpdatedState(onFinished)
    val visibility = remember { MutableTransitionState(visible) }
    visibility.targetState = visible
    AnimatedVisibility(
        visibleState = visibility,
        exit = fadeOut(tween(ExitDurationMillis)) +
            shrinkVertically(tween(ExitDurationMillis), shrinkTowards = Alignment.Top)
    ) {
        content()
    }
    // Complete immediately if the lazy list disposes this row during its exit.
    if (!visible) {
        if (visibility.isIdle && !visibility.currentState) {
            LaunchedEffect(Unit) { finish.value() }
        }
        DisposableEffect(Unit) {
            onDispose { finish.value() }
        }
    }
}
