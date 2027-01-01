package com.teknohole.serakarsa.core.designsystem.components

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoadingVisibilityTest {
    @Test
    fun fastResponseSkipsSkeleton(): Unit = runTest {
        val visibility = LoadingVisibility(testScheduler.timeSource)
        val request = launch { visibility.update(true) }
        advanceTimeBy(199)
        request.cancel()
        visibility.update(false)
        advanceTimeBy(500)
        assertFalse(visibility.isVisible)
    }

    @Test
    fun skeletonStaysVisibleForAtLeastThreeHundredMilliseconds() = runTest {
        val visibility = LoadingVisibility(testScheduler.timeSource)
        launch { visibility.update(true) }
        advanceTimeBy(199)
        assertFalse(visibility.isVisible)
        advanceTimeBy(51)
        assertTrue(visibility.isVisible)
        launch { visibility.update(false) }
        advanceTimeBy(249)
        assertTrue(visibility.isVisible)
        advanceTimeBy(1)
        runCurrent()
        assertFalse(visibility.isVisible)
    }

    @Test
    fun newRequestCancelsPendingHideWithoutRestartingMinimumDuration() = runTest {
        val visibility = LoadingVisibility(testScheduler.timeSource)
        visibility.update(true)
        val hide = launch { visibility.update(false) }
        advanceTimeBy(100)
        hide.cancel()
        visibility.update(true)
        advanceTimeBy(500)
        assertTrue(visibility.isVisible)
        launch { visibility.update(false) }
        runCurrent()
        assertFalse(visibility.isVisible)
    }
}
