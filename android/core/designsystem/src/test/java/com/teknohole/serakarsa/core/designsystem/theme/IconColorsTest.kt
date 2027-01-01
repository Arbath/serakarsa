package com.teknohole.serakarsa.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class IconColorsTest {
    @Test
    fun semanticPairsAreReadableForIconsAndSnackbarText() {
        IconRole.entries.forEach { role ->
            val colors = lightScheme.iconColors(role)
            assertContrast(colors.foreground, colors.background)
        }
    }

    private fun assertContrast(foreground: Color, background: Color) {
        val light = maxOf(foreground.luminance(), background.luminance())
        val dark = minOf(foreground.luminance(), background.luminance())
        val contrast = (light + 0.05f) / (dark + 0.05f)
        assertTrue("Contrast was $contrast for $foreground on $background", contrast >= 4.5f)
    }
}
