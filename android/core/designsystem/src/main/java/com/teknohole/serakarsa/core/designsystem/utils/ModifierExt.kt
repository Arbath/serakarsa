package com.teknohole.serakarsa.core.designsystem.utils

import android.annotation.SuppressLint
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

@SuppressLint("UnnecessaryComposedModifier")
@Composable
fun Modifier.serakarsaCardShadow(
    shape: Shape = MaterialTheme.shapes.medium
): Modifier = composed {
    this.dropShadow(
        shape = shape,
        shadow = Shadow(
            color = Color.Black,
            offset = DpOffset(x = 0.dp, y = 1.dp),
            radius = 2.dp,
            spread = 0.dp,
            alpha = 0.05f,
        )
    )
}

