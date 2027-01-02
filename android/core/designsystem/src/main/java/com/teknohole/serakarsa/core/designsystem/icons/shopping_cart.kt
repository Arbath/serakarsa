package com.teknohole.serakarsa.core.designsystem.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

// Material Icons "shopping_cart" (Apache License 2.0).
@Suppress("CheckReturnValue")
val MaterialSymbolsShoppingCart: ImageVector
    get() {
        if (_MaterialSymbolsShoppingCart != null) {
            return _MaterialSymbolsShoppingCart!!
        }

        _MaterialSymbolsShoppingCart = ImageVector.Builder(
            name = "shopping_cart",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
                pathFillType = PathFillType.NonZero
            ) {
                // Wheel kiri.
                moveTo(7f, 18f)
                curveTo(5.9f, 18f, 5.01f, 18.9f, 5.01f, 20f)
                curveTo(5.01f, 21.1f, 5.9f, 22f, 7f, 22f)
                curveTo(8.1f, 22f, 9f, 21.1f, 9f, 20f)
                curveTo(9f, 18.9f, 8.1f, 18f, 7f, 18f)
                close()

                // Badan keranjang dan gagang.
                moveTo(1f, 2f)
                lineTo(1f, 4f)
                lineTo(3f, 4f)
                lineTo(6.6f, 11.59f)
                lineTo(5.25f, 14.04f)
                curveTo(5.09f, 14.32f, 5f, 14.65f, 5f, 15f)
                curveTo(5f, 16.1f, 5.9f, 17f, 7f, 17f)
                lineTo(19f, 17f)
                lineTo(19f, 15f)
                lineTo(7.42f, 15f)
                curveTo(7.28f, 15f, 7.17f, 14.89f, 7.17f, 14.75f)
                lineTo(7.2f, 14.63f)
                lineTo(8.1f, 13f)
                lineTo(15.55f, 13f)
                curveTo(16.3f, 13f, 16.96f, 12.59f, 17.3f, 11.97f)
                lineTo(20.88f, 5.48f)
                curveTo(20.96f, 5.34f, 21f, 5.17f, 21f, 5f)
                curveTo(21f, 4.45f, 20.55f, 4f, 20f, 4f)
                lineTo(5.21f, 4f)
                lineTo(4.27f, 2f)
                lineTo(1f, 2f)
                close()

                // Wheel kanan.
                moveTo(17f, 18f)
                curveTo(15.9f, 18f, 15.01f, 18.9f, 15.01f, 20f)
                curveTo(15.01f, 21.1f, 15.9f, 22f, 17f, 22f)
                curveTo(18.1f, 22f, 19f, 21.1f, 19f, 20f)
                curveTo(19f, 18.9f, 18.1f, 18f, 17f, 18f)
                close()
            }
        }.build()

        return _MaterialSymbolsShoppingCart!!
    }

private var _MaterialSymbolsShoppingCart: ImageVector? = null
