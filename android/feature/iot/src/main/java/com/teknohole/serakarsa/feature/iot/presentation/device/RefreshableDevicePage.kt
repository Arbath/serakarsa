package com.teknohole.serakarsa.feature.iot.presentation.device

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.teknohole.serakarsa.core.common.result.UiResource

internal val UiResource<*>.isRefreshing: Boolean
    get() = this is UiResource.Loading && previousData != null

@Composable
internal fun RefreshableDevicePage(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    content: @Composable () -> Unit
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        // Forward unconsumed drags from headers and empty space to PullToRefreshBox.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .scrollable(rememberScrollableState { 0f }, Orientation.Vertical)
        ) {
            content()
        }
    }
}
