package com.teknohole.serakarsa.feature.iot.presentation.device

import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDeviceSensors
import com.teknohole.serakarsa.core.domain.model.iot.DummyIoTDevices
import com.teknohole.serakarsa.core.domain.model.iot.DummyIotRelays
import com.teknohole.serakarsa.feature.iot.presentation.device.components.IotRelayItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DevicePagerTest {
    @get:Rule val compose = createComposeRule()

    private fun showDevice(onToggle: (String, Boolean) -> Unit = { _, _ -> }) {
        val data = createDeviceDetailUiState()
        compose.setContent {
            SerakarsaTheme {
                IotDeviceDetailContent(
                    state = data,
                    onToggleRelay = onToggle,
                    pagerState = rememberPagerState { 2 },
                    shimmerProgress = rememberShimmerProgress()
                )
            }
        }
    }

    private fun swipePage(left: Boolean, yPosition: Float? = null) {
        compose.onRoot().performTouchInput {
            val y = yPosition ?: height * 0.7f
            val start = Offset(width * 0.15f, y)
            val end = Offset(width * 0.85f, y)
            if (left) swipe(end, start) else swipe(start, end)
        }
    }

    @Test
    fun tapAndSwipeKeepSelectionInSync() {
        showDevice()
        compose.onNodeWithText("Jadwal").performClick()
        compose.onNodeWithText("Jadwal").assertIsSelected()
        swipePage(left = false)
        compose.onNodeWithText("Perangkat").assertIsSelected()
        swipePage(left = true)
        compose.onNodeWithText("Jadwal").assertIsSelected()
    }

    @Test
    fun sensorSwipesStopAtLastCard() {
        showDevice()
        compose.onNodeWithText(DummyIoTDevices.first().name).assertDoesNotExist()
        DummyIoTDeviceSensors.forEach { sensor ->
            val node = compose.onNodeWithText(sensor.name).assertIsDisplayed()
            swipePage(left = true, yPosition = node.fetchSemanticsNode().boundsInRoot.center.y)
        }
        compose.onNodeWithText("Perangkat").assertIsSelected()
        compose.onNodeWithText(DummyIoTDeviceSensors.last().name).assertIsDisplayed()
    }

    @Test
    fun blankRelayDescriptionHasNoTextNode() {
        val relay = DummyIotRelays.first().copy(description = "   ")
        compose.setContent { SerakarsaTheme { IotRelayItem(relay = relay) } }
        compose.onNodeWithText(relay.name).assertIsDisplayed()
        compose.onNodeWithText(relay.description).assertDoesNotExist()
    }

    @Test
    fun longDeviceNameKeepsUnknownStatusAndSerialVisible() {
        val device = DummyIoTDevices.first().copy(name = "Greenhouse ".repeat(10), status = null)
        compose.setContent {
            SerakarsaTheme {
                IotDeviceDetailTopBar(
                    deviceUiState = UiResource.Success(device),
                    shimmerProgress = rememberShimmerProgress()
                )
            }
        }
        compose.onNodeWithText("Belum diketahui").assertIsDisplayed()
        compose.onNodeWithText(device.serial, substring = true).assertIsDisplayed()
    }

    @Test
    fun switchGestureAndCancelledSwipeStayOnDevicePage() {
        var toggled = false
        showDevice { _, _ -> toggled = true }
        compose.onRoot().performTouchInput {
            down(center)
            moveTo(Offset(width * 0.3f, center.y))
            cancel()
        }
        compose.onNodeWithText("Perangkat").assertIsSelected()
        val firstSwitch = compose.onAllNodes(isToggleable())[0]
        firstSwitch.performTouchInput { swipe(center, Offset(-width * 4f, center.y)) }
        compose.onNodeWithText("Perangkat").assertIsSelected()
        firstSwitch.performClick()
        compose.runOnIdle { check(toggled) }
    }

    @Test
    fun pullRefreshesOnlyTheActivePageEvenWhenListsAreEmpty() {
        var devices = 0
        var schedules = 0
        val data = createDeviceDetailUiState().copy(
            relaysState = UiResource.Success(emptyList()),
            schedulesState = UiResource.Success(emptyList())
        )
        compose.setContent {
            SerakarsaTheme {
                IotDeviceDetailContent(
                    state = data,
                    pagerState = rememberPagerState { 2 },
                    shimmerProgress = rememberShimmerProgress(),
                    onRefreshDevice = { devices++ },
                    onRefreshSchedule = { schedules++ }
                )
            }
        }
        val sensor = compose.onNodeWithText(DummyIoTDeviceSensors.first().name)
        val y = sensor.fetchSemanticsNode().boundsInRoot.center.y
        compose.onRoot().performTouchInput {
            swipe(Offset(center.x, y), Offset(center.x, height * 0.9f))
        }
        compose.runOnIdle {
            assertEquals(1, devices)
            assertEquals(0, schedules)
        }
        compose.onNodeWithText("Jadwal").performClick()
        compose.onNodeWithText("Jadwal").assertIsSelected()
        compose.onRoot().performTouchInput {
            swipe(Offset(center.x, height * 0.35f), Offset(center.x, height * 0.9f))
        }
        compose.runOnIdle {
            assertEquals(1, devices)
            assertEquals(1, schedules)
        }
    }
}
