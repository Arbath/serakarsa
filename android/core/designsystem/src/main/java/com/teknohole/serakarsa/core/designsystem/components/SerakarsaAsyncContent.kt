package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun SerakarsaAsyncContent(
    isLoading: Boolean,
    loading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    content: @Composable () -> Unit
) {
    val showSkeleton = rememberLoadingVisibility(isLoading)

    Box(modifier) {
        // Skip the transition entirely when the response beats the skeleton.
        if (isLoading && !showSkeleton) return@Box

        Crossfade(
            targetState = showSkeleton,
            animationSpec = tween(if (isError) 200 else 250),
            label = "Async content"
        ) { visible ->
            if (visible) loading() else content()
        }
    }
}
