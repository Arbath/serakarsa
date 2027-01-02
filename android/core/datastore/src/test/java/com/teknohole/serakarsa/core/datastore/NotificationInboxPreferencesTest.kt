package com.teknohole.serakarsa.core.datastore

import androidx.test.core.app.ApplicationProvider
import com.teknohole.serakarsa.core.datastore.model.StoredNotification
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class NotificationInboxPreferencesTest {

    private lateinit var preferences: NotificationInboxPreferencesImpl
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    private fun notification(id: String, receivedAt: Long = System.currentTimeMillis(), isRead: Boolean = false) =
        StoredNotification(
            id = id,
            title = "Judul $id",
            body = "Isi $id",
            category = "system",
            receivedAt = receivedAt,
            isRead = isRead
        )

    @Before
    fun setUp() = runTest {
        context.filesDir.resolve("datastore").deleteRecursively()
        preferences = NotificationInboxPreferencesImpl(context)
        preferences.clear()
    }

    @After
    fun tearDown() = runTest {
        preferences.clear()
    }

    @Test
    fun addNotification_whenDuplicateId_isIgnored() = runTest {
        assertTrue(preferences.addNotification(notification("a")))
        assertFalse(preferences.addNotification(notification("a")))

        assertEquals(1, preferences.getNotifications().size)
    }

    @Test
    fun addNotification_keepsNewestFirst() = runTest {
        preferences.addNotification(notification("old", receivedAt = 1_000L))
        preferences.addNotification(notification("new", receivedAt = 2_000L))

        assertEquals(listOf("new", "old"), preferences.getNotifications().map { it.id })
    }

    @Test
    fun addNotification_dropsOldestBeyondLimit() = runTest {
        repeat(105) { index ->
            preferences.addNotification(notification(id = "n$index", receivedAt = index.toLong()))
        }

        val stored = preferences.getNotifications()
        assertEquals(NotificationInboxPreferencesImpl.MAX_ITEMS, stored.size)
        assertFalse(stored.any { it.id == "n0" })
        assertTrue(stored.any { it.id == "n104" })
    }

    @Test
    fun markAsRead_setsOnlyRequestedItem() = runTest {
        preferences.addNotification(notification("a"))
        preferences.addNotification(notification("b"))

        preferences.markAsRead("a")

        val stored = preferences.getNotifications().associateBy { it.id }
        assertTrue(stored.getValue("a").isRead)
        assertFalse(stored.getValue("b").isRead)
    }

    @Test
    fun markAllAsRead_setsEveryItem() = runTest {
        preferences.addNotification(notification("a"))
        preferences.addNotification(notification("b"))

        preferences.markAllAsRead()

        assertTrue(preferences.getNotifications().all { it.isRead })
    }

    @Test
    fun deleteNotification_removesItem() = runTest {
        preferences.addNotification(notification("a"))
        preferences.addNotification(notification("b"))

        assertTrue(preferences.deleteNotification("a"))
        assertFalse(preferences.deleteNotification("tidak-ada"))
        assertEquals(listOf("b"), preferences.getNotifications().map { it.id })
    }

    @Test
    fun observeNotifications_emitsStoredItems() = runTest {
        preferences.addNotification(notification("a"))

        assertEquals(listOf("a"), preferences.observeNotifications().first().map { it.id })
    }

    @Test
    fun clear_removesEverything() = runTest {
        preferences.addNotification(notification("a"))

        preferences.clear()

        assertTrue(preferences.getNotifications().isEmpty())
    }
}