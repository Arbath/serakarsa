package com.teknohole.serakarsa.feature.iot.presentation.device.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs

// Keep edge drags and flings inside the sensor pager while allowing vertical scroll.
private object HorizontalBoundary : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) =
        Offset(available.x, 0f)

    override suspend fun onPostFling(consumed: Velocity, available: Velocity) =
        Velocity(available.x, 0f)
}

internal fun Modifier.keepHorizontalGestures() = nestedScroll(HorizontalBoundary).pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        while (true) {
            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) break
            val delta = change.position - down.position
            if (abs(delta.y) > abs(delta.x) && abs(delta.y) > viewConfiguration.touchSlop) break
            if (abs(delta.x) > viewConfiguration.touchSlop) change.consume()
        }
    }
}
