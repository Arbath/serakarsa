package com.teknohole.serakarsa.navigation

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.espresso.Espresso.pressBack
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ExitAppHandlerTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun backPopsDetailBeforeOfferingExitAndRequiresConfirmation() {
        var exits = 0
        compose.setContent {
            ExitAppHandler { exits++ }
            val nav = rememberNavController()
            NavHost(nav, startDestination = "home") {
                composable("home") {
                    androidx.compose.material3.Button(onClick = { nav.navigate("detail") }) {
                        Text("Buka detail")
                    }
                }
                composable("detail") { Text("Detail") }
            }
        }
        compose.onNodeWithText("Buka detail").performClick()
        compose.onNodeWithText("Detail").assertIsDisplayed()
        pressBack()
        compose.onNodeWithText("Buka detail").assertIsDisplayed()
        compose.onNodeWithText("Keluar").assertDoesNotExist()
        pressBack()
        compose.onNodeWithText("Batal").performClick()
        compose.onNodeWithText("Keluar").assertDoesNotExist()
        pressBack()
        compose.onNodeWithText("Keluar").assertIsDisplayed()
        pressBack()
        compose.onNodeWithText("Keluar").assertDoesNotExist()
        compose.runOnIdle { assertEquals(0, exits) }
        pressBack()
        compose.onNodeWithText("Keluar").performClick()
        compose.runOnIdle { assertEquals(1, exits) }
    }
}
