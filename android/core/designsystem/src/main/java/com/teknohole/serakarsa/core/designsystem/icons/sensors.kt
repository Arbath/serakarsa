package com.teknohole.serakarsa.core.designsystem.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
val sensors: ImageVector
    get() {
        if (_sensors != null) {
            return _sensors!!
        }
        _sensors =
            ImageVector.Builder(
                name = "sensors",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.NonZero,
                    ) {
                        moveTo(4.93f, 19.08f)
                        quadTo(3.58f, 17.7f, 2.79f, 15.89f)
                        reflectiveQuadTo(2f, 12f)
                        quadTo(2f, 9.9f, 2.79f, 8.09f)
                        reflectiveQuadTo(4.93f, 4.93f)
                        lineTo(6.35f, 6.35f)
                        quadTo(5.25f, 7.45f, 4.63f, 8.9f)
                        reflectiveQuadTo(4f, 12f)
                        quadToRelative(0f, 1.67f, 0.63f, 3.13f)
                        reflectiveQuadToRelative(1.73f, 2.52f)
                        lineTo(4.93f, 19.08f)
                        close()
                        moveTo(7.75f, 16.25f)
                        quadTo(6.95f, 15.43f, 6.48f, 14.34f)
                        reflectiveQuadTo(6f, 12f)
                        quadTo(6f, 10.73f, 6.48f, 9.64f)
                        reflectiveQuadTo(7.75f, 7.75f)
                        lineTo(9.18f, 9.17f)
                        quadTo(8.63f, 9.73f, 8.31f, 10.45f)
                        reflectiveQuadTo(8f, 12f)
                        reflectiveQuadToRelative(0.31f, 1.55f)
                        reflectiveQuadToRelative(0.86f, 1.28f)
                        lineTo(7.75f, 16.25f)
                        close()
                        moveToRelative(2.84f, -2.84f)
                        quadTo(10f, 12.83f, 10f, 12f)
                        reflectiveQuadToRelative(0.59f, -1.41f)
                        reflectiveQuadTo(12f, 10f)
                        reflectiveQuadToRelative(1.41f, 0.59f)
                        quadTo(14f, 11.18f, 14f, 12f)
                        reflectiveQuadToRelative(-0.59f, 1.41f)
                        reflectiveQuadTo(12f, 14f)
                        reflectiveQuadTo(10.59f, 13.41f)
                        close()
                        moveToRelative(5.66f, 2.84f)
                        lineTo(14.83f, 14.83f)
                        quadToRelative(0.55f, -0.55f, 0.86f, -1.28f)
                        reflectiveQuadTo(16f, 12f)
                        reflectiveQuadTo(15.69f, 10.45f)
                        reflectiveQuadTo(14.83f, 9.17f)
                        lineTo(16.25f, 7.75f)
                        quadToRelative(0.8f, 0.8f, 1.28f, 1.89f)
                        reflectiveQuadTo(18f, 12f)
                        quadToRelative(0f, 1.25f, -0.47f, 2.34f)
                        quadToRelative(-0.48f, 1.09f, -1.28f, 1.91f)
                        close()
                        moveToRelative(2.82f, 2.82f)
                        lineTo(17.65f, 17.65f)
                        quadToRelative(1.1f, -1.1f, 1.72f, -2.55f)
                        reflectiveQuadTo(20f, 12f)
                        quadTo(20f, 10.33f, 19.38f, 8.88f)
                        reflectiveQuadTo(17.65f, 6.35f)
                        lineTo(19.08f, 4.93f)
                        quadToRelative(1.35f, 1.35f, 2.14f, 3.16f)
                        reflectiveQuadTo(22f, 12f)
                        quadToRelative(0f, 2.07f, -0.79f, 3.89f)
                        reflectiveQuadToRelative(-2.14f, 3.19f)
                        close()
                    }
                }
                .build()
        return _sensors!!
    }

private var _sensors: ImageVector? = null
