package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogActions
import com.teknohole.serakarsa.core.designsystem.components.iot.IotDeviceSensorDHT22Item
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.domain.model.iot.IotDeviceSensorData
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w600dp-h960dp-mdpi")
class SerakarsaLayoutTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun labelsFitAndButtonsStayClickableAtLargeFontSizes() {
        val width = mutableStateOf(320)
        val scale = mutableStateOf(1f)
        var clicks = 0
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, scale.value)) {
                SerakarsaTheme {
                    Column(Modifier.width((width.value - 32).dp)) {
                        SerakarsaMenuRow(
                            icon = MaterialSymbolsDelete,
                            role = IconRole.Danger,
                            title = "Hapus Akun",
                            subtitle = "Hapus akun secara permanen"
                        )
                        SerakarsaMenuRow(
                            icon = MaterialSymbolsDelete,
                            title = "Edit Informasi Profil"
                        )
                        SerakarsaMenuRow(
                            icon = MaterialSymbolsDelete,
                            title = "Reset Password"
                        )
                        SerakarsaOutlinedButton(
                            text = "Kelola Perangkat",
                            onClick = { clicks++ }
                        )
                    }
                }
            }
        }

        for (screen in listOf(320, 360, 600)) {
            for (fontScale in listOf(1f, 1.3f, 2f)) {
                compose.runOnIdle {
                    width.value = screen
                    scale.value = fontScale
                }
                assertLabelFits("Edit Informasi Profil", 16f)
                assertLabelFits("Reset Password", 16f)
                assertLabelFits("Hapus Akun", 16f)
                assertLabelFits("Hapus akun secara permanen", 13f)
                assertLabelFits("Kelola Perangkat", 14f)
                compose.onNodeWithText("Kelola Perangkat")
                    .assertHeightIsAtLeast(48.dp)
                    .performClick()
            }
        }
        compose.runOnIdle { assertEquals(9, clicks) }
    }

    @Test
    fun sensorValuesAndDialogActionsFitInNarrowLayout() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, 2f)) {
                SerakarsaTheme {
                    Column(Modifier.width(256.dp)) {
                        IotDeviceSensorDHT22Item(
                            sensorName = "Greenhouse",
                            sensorCount = 1,
                            sensorData = IotDeviceSensorData.IotSensorDataDHT22(27.5, 68.0)
                        )
                        SerakarsaDialogActions {
                            SerakarsaOutlinedButton(text = "Batal", onClick = {})
                            SerakarsaFilledButton(text = "Hapus", onClick = {}, filledWidth = false)
                        }
                    }
                }
            }
        }
        assertLabelFits("27.5°C", 16f)
        assertLabelFits("68.0%", 16f)
        assertLabelFits("Batal", 14f)
        assertLabelFits("Hapus", 14f)
    }

    private fun assertLabelFits(text: String, size: Float) {
        val results = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(text, useUnmergedTree = true)
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        val layout = results.single()
        // Compose rounds the measured size to pixels. Check the actual line edges.
        val last = layout.lineCount - 1
        assertEquals(text.length, layout.getLineEnd(last))
        assertTrue(text, layout.getLineBottom(last) <= layout.size.height + 1f)
        for (line in 0..last) {
            assertFalse(text, layout.isLineEllipsized(line))
            assertTrue(text, layout.getLineLeft(line) >= -1f)
            val right = layout.getLineRight(line)
            val info = "$text line $line ends at $right, size=${layout.size}, left=${layout.getLineLeft(line)}"
            assertTrue(info, right <= layout.size.width + 1f)
        }
        assertEquals(size, layout.layoutInput.style.fontSize.value, 0.01f)
    }
}
