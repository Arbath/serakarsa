package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.delay

private const val LOADING_DELAY_MS = 200L
private const val MIN_VISIBLE_MS = 300L

@Composable
internal fun rememberLoadingVisibility(isLoading: Boolean): Boolean {
    val visibility = remember { LoadingVisibility() }
    LaunchedEffect(isLoading) {
        visibility.update(isLoading)
    }
    return visibility.isVisible
}

internal class LoadingVisibility(
    private val clock: TimeSource = TimeSource.Monotonic
) {
    private var shownAt by mutableStateOf<TimeMark?>(null)
    val isVisible: Boolean get() = shownAt != null

    // LaunchedEffect cancels a pending show or hide when the request changes.
    suspend fun update(isLoading: Boolean) {
        if (isLoading) {
            if (isVisible) return
            delay(LOADING_DELAY_MS)
            shownAt = clock.markNow()
        } else {
            val start = shownAt ?: return
            delay((MIN_VISIBLE_MS - start.elapsedNow().inWholeMilliseconds).coerceAtLeast(0L))
            shownAt = null
        }
    }
}
