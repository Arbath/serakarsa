package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.teknohole.serakarsa.core.designsystem.components.bottomsheet.NavigableBottomSheet
import com.teknohole.serakarsa.core.designsystem.components.bottomsheet.rememberSheetNavigator
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SheetNavigationTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun dirtyFormCanContinueOrReturnToDetail() {
        var closed = false
        compose.setContent {
            val nav = rememberSheetNavigator("Detail")
            NavigableBottomSheet(nav, { it }, { closed = true }, dirty = nav.canGoBack) { page ->
                if (page == "Detail") {
                    TextButton(onClick = { nav.navigate("Nama") }) { Text("Edit") }
                } else Text("Draft")
            }
        }
        fun tap(label: String) { compose.onNodeWithText(label).performClick() }
        tap("Edit")
        tap("Kembali")
        tap("Lanjutkan mengedit")
        compose.onNodeWithText("Draft").assertExists()
        tap("Kembali")
        tap("Buang perubahan")
        compose.onNodeWithText("Detail").assertExists()
        assertFalse(closed)
    }
}
