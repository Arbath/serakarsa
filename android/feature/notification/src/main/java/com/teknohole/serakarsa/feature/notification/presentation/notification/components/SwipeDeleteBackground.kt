package com.teknohole.serakarsa.feature.notification.presentation.notification.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import kotlin.math.roundToInt

@Composable
internal fun SwipeDeleteBackground(
    offset: () -> Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.errorContainer)
    ) {
        Icon(
            imageVector = MaterialSymbolsDelete,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier
                .layout { measurable, constraints ->
                    val icon = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                    val width = constraints.maxWidth
                    val height = constraints.maxHeight
                    layout(width, height) {
                        val drag = offset()
                        val revealed = (-drag).coerceIn(0f, width.toFloat())
                        val center = width - revealed / 2
                        val scale = (revealed / 96.dp.toPx()).coerceIn(0f, 1f)
                        icon.placeRelativeWithLayer(
                            x = (center - icon.width / 2f).roundToInt(),
                            y = (height - icon.height) / 2
                        ) {
                            scaleX = scale
                            scaleY = scale
                        }
                    }
                }
                .size(32.dp)
        )
    }
}
