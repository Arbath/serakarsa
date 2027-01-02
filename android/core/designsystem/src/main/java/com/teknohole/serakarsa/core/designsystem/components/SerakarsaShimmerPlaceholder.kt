package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.teknohole.serakarsa.core.designsystem.utils.shimmer

@Composable
fun SerakarsaShimmerPlaceholder(
    progress: State<Float>,
    modifier: Modifier = Modifier,
    baseColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    highlightColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    shape: Shape = CircleShape,
) {
    Box(modifier = modifier.shimmer(progress, baseColor, highlightColor, shape = shape))
}