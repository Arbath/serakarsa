package com.teknohole.serakarsa.core.designsystem.utils

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.withTransform

// State animasi yang bisa dibagikan ke seluruh skeleton.
@Composable
fun rememberShimmerProgress(
    durationMillis: Int = 1200
): State<Float> {
    val transition = rememberInfiniteTransition(
        label = "shimmer_transition"
    )

    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = durationMillis,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_progress"
    )
}

// Modifier shimmer dengan warna otomatis mengikuti Material Theme.
@Composable
fun Modifier.shimmer(
    progress: State<Float>,
    baseColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    highlightColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    shape: Shape = CircleShape,
    bandWidthFraction: Float = 0.45f
): Modifier {
    return clip(shape)
        .drawWithCache {
            // Mengambil ukuran aktual komponen.
            val width = size.width
            val height = size.height

            val bandWidth = (width * bandWidthFraction)
                .coerceAtLeast(24f)
            val shimmerBrush = Brush.linearGradient(
                colors = listOf(
                    baseColor,
                    highlightColor,
                    baseColor
                ),
                start = Offset.Zero,
                end = Offset(
                    x = bandWidth,
                    y = 0f
                )
            )


            onDrawBehind {
                // Menggambar warna dasar.
                drawRect(baseColor)

                // Menghitung posisi highlight.
                val startX = -bandWidth +
                        (width + bandWidth) * progress.value

                withTransform({ translate(left = startX, top = 0f) }) {
                    drawRect(
                        brush = shimmerBrush,
                        topLeft = Offset.Zero,
                        size = Size(
                            width = bandWidth,
                            height = height
                        )
                    )
                }
            }
        }
}