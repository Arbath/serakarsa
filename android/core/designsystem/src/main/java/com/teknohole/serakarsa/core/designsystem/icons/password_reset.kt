package com.teknohole.serakarsa.core.designsystem.icons

/*
MIT License

Copyright (c) 2020 Microsoft Corporation

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
*/
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val FluentuiSystemIconsPasswordReset: ImageVector
    get() {
        if (_FluentuiSystemIconsPasswordReset != null) return _FluentuiSystemIconsPasswordReset!!

        _FluentuiSystemIconsPasswordReset = ImageVector.Builder(
            name = "password-reset",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 48f,
            viewportHeight = 48f
        ).apply {
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(4f, 13.25f)
                curveTo(4f, 9.79822f, 6.79822f, 7f, 10.25f, 7f)
                horizontalLineTo(37.75f)
                curveTo(41.2018f, 7f, 44f, 9.79822f, 44f, 13.25f)
                verticalLineTo(28.5143f)
                curveTo(43.2447f, 27.8905f, 42.4048f, 27.3657f, 41.5f, 26.9596f)
                verticalLineTo(13.25f)
                curveTo(41.5f, 11.1789f, 39.8211f, 9.5f, 37.75f, 9.5f)
                horizontalLineTo(10.25f)
                curveTo(8.17893f, 9.5f, 6.5f, 11.1789f, 6.5f, 13.25f)
                verticalLineTo(28.75f)
                curveTo(6.5f, 30.8211f, 8.17893f, 32.5f, 10.25f, 32.5f)
                horizontalLineTo(23.9038f)
                lineTo(26.4038f, 35f)
                horizontalLineTo(10.25f)
                curveTo(6.79822f, 35f, 4f, 32.2018f, 4f, 28.75f)
                verticalLineTo(13.25f)
                close()
                moveTo(33.25f, 25f)
                curveTo(32.9485f, 25f, 32.6719f, 24.8932f, 32.456f, 24.7155f)
                curveTo(32.3881f, 24.3063f, 32.2418f, 23.9077f, 32.0169f, 23.5437f)
                curveTo(32.1153f, 22.9515f, 32.6299f, 22.5f, 33.25f, 22.5f)
                horizontalLineTo(37.75f)
                curveTo(38.4404f, 22.5f, 39f, 23.0596f, 39f, 23.75f)
                curveTo(39f, 24.4404f, 38.4404f, 25f, 37.75f, 25f)
                horizontalLineTo(33.25f)
                close()
                moveTo(26.7678f, 21f)
                lineTo(28.0119f, 22.2441f)
                curveTo(27.6264f, 22.4028f, 27.2651f, 22.6387f, 26.9519f, 22.9519f)
                lineTo(26.068f, 23.8358f)
                lineTo(25f, 22.7678f)
                lineTo(23.1339f, 24.6339f)
                curveTo(22.6457f, 25.122f, 21.8543f, 25.122f, 21.3661f, 24.6339f)
                curveTo(20.878f, 24.1457f, 20.878f, 23.3543f, 21.3661f, 22.8661f)
                lineTo(23.2322f, 21f)
                lineTo(21.3661f, 19.1339f)
                curveTo(20.878f, 18.6457f, 20.878f, 17.8543f, 21.3661f, 17.3661f)
                curveTo(21.8543f, 16.878f, 22.6457f, 16.878f, 23.1339f, 17.3661f)
                lineTo(25f, 19.2322f)
                lineTo(26.8661f, 17.3661f)
                curveTo(27.3543f, 16.878f, 28.1457f, 16.878f, 28.6339f, 17.3661f)
                curveTo(29.122f, 17.8543f, 29.122f, 18.6457f, 28.6339f, 19.1339f)
                lineTo(26.7678f, 21f)
                close()
                moveTo(10.3661f, 17.3661f)
                curveTo(10.8543f, 16.878f, 11.6457f, 16.878f, 12.1339f, 17.3661f)
                lineTo(14f, 19.2322f)
                lineTo(15.8661f, 17.3661f)
                curveTo(16.3543f, 16.878f, 17.1457f, 16.878f, 17.6339f, 17.3661f)
                curveTo(18.122f, 17.8543f, 18.122f, 18.6457f, 17.6339f, 19.1339f)
                lineTo(15.7678f, 21f)
                lineTo(17.6339f, 22.8661f)
                curveTo(18.122f, 23.3543f, 18.122f, 24.1457f, 17.6339f, 24.6339f)
                curveTo(17.1457f, 25.122f, 16.3543f, 25.122f, 15.8661f, 24.6339f)
                lineTo(14f, 22.7678f)
                lineTo(12.1339f, 24.6339f)
                curveTo(11.6457f, 25.122f, 10.8543f, 25.122f, 10.3661f, 24.6339f)
                curveTo(9.87796f, 24.1457f, 9.87796f, 23.3543f, 10.3661f, 22.8661f)
                lineTo(12.2322f, 21f)
                lineTo(10.3661f, 19.1339f)
                curveTo(9.87796f, 18.6457f, 9.87796f, 17.8543f, 10.3661f, 17.3661f)
                close()
                moveTo(30.1339f, 26.1339f)
                curveTo(30.622f, 25.6457f, 30.622f, 24.8543f, 30.1339f, 24.3661f)
                curveTo(29.6457f, 23.878f, 28.8543f, 23.878f, 28.3661f, 24.3661f)
                lineTo(24.3661f, 28.3661f)
                curveTo(23.878f, 28.8543f, 23.878f, 29.6457f, 24.3661f, 30.1339f)
                lineTo(28.3661f, 34.1339f)
                curveTo(28.8543f, 34.622f, 29.6457f, 34.622f, 30.1339f, 34.1339f)
                curveTo(30.622f, 33.6457f, 30.622f, 32.8543f, 30.1339f, 32.3661f)
                lineTo(28.2678f, 30.5f)
                horizontalLineTo(37.0001f)
                curveTo(40.5899f, 30.5f, 43.5001f, 33.4101f, 43.5001f, 37f)
                curveTo(43.5001f, 40.5899f, 40.5899f, 43.5f, 37.0001f, 43.5f)
                curveTo(33.7694f, 43.5f, 31.0872f, 41.1419f, 30.5847f, 38.0531f)
                curveTo(30.4739f, 37.3717f, 29.8317f, 36.9092f, 29.1503f, 37.0201f)
                curveTo(28.4689f, 37.1309f, 28.0063f, 37.7731f, 28.1172f, 38.4545f)
                curveTo(28.8133f, 42.7337f, 32.524f, 46f, 37.0001f, 46f)
                curveTo(41.9706f, 46f, 46.0001f, 41.9706f, 46.0001f, 37f)
                curveTo(46.0001f, 32.0294f, 41.9706f, 28f, 37.0001f, 28f)
                horizontalLineTo(28.2678f)
                lineTo(30.1339f, 26.1339f)
                close()
            }
        }.build()

        return _FluentuiSystemIconsPasswordReset!!
    }

private var _FluentuiSystemIconsPasswordReset: ImageVector? = null