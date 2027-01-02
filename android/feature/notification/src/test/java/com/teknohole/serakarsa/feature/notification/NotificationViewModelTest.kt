package com.teknohole.serakarsa.feature.notification

import com.teknohole.serakarsa.core.domain.model.notification.AppNotification
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import com.teknohole.serakarsa.core.domain.repository.NotificationInboxRepository
import com.teknohole.serakarsa.feature.notification.domain.usecase.AddNotificationUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.DeleteAllNotificationsUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.DeleteNotificationUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.MarkAllNotificationsReadUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.MarkNotificationReadUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.ObserveNotificationsUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.RefreshNotificationsUseCase
import com.teknohole.serakarsa.feature.notification.presentation.notification.NotificationFilter
import com.teknohole.serakarsa.feature.notification.presentation.notification.NotificationUiEvent
import com.teknohole.serakarsa.feature.notification.presentation.notification.NotificationViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeInboxRepository
    private lateinit var viewModel: NotificationViewModel

    private val now = Date()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeInboxRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel(): NotificationViewModel = NotificationViewModel(
        observeNotificationsUseCase = ObserveNotificationsUseCase(repository),
        markNotificationReadUseCase = MarkNotificationReadUseCase(repository),
        markAllNotificationsReadUseCase = MarkAllNotificationsReadUseCase(repository),
        deleteNotificationUseCase = DeleteNotificationUseCase(repository),
        deleteAllNotificationsUseCase = DeleteAllNotificationsUseCase(repository),
        addNotificationUseCase = AddNotificationUseCase(repository),
        refreshNotificationsUseCase = RefreshNotificationsUseCase(repository)
    )

    private fun notification(
        id: String,
        category: NotificationCategory = NotificationCategory.SYSTEM,
        minutesAgo: Long = 1,
        isRead: Boolean = false,
        screen: String? = null
    ) = AppNotification(
        id = id,
        title = "Judul $id",
        body = "Isi $id",
        category = category,
        receivedAt = Date(now.time - minutesAgo * 60_000),
        isRead = isRead,
        targetScreen = screen
    )

    @Test
    fun initialState_showsLoadingBeforeDataArrives() = runTest {
        viewModel = buildViewModel()

        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun notifications_areGroupedIntoTodayAndYesterday() = runTest {
        repository.items.value = listOf(
            notification("today", minutesAgo = 5),
            notification("yesterday", minutesAgo = 60 * 26)
        )

        viewModel = buildViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.groups.size)
    }

    @Test
    fun unreadCount_countsOnlyUnreadItems() = runTest {
        repository.items.value = listOf(
            notification("a", isRead = false),
            notification("b", isRead = true),
            notification("c", isRead = false)
        )

        viewModel = buildViewModel()
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.unreadCount)
    }

    @Test
    fun filterPromo_showsOnlyPromoItems() = runTest {
        repository.items.value = listOf(
            notification("promo", category = NotificationCategory.PROMO),
            notification("system", category = NotificationCategory.SYSTEM)
        )

        viewModel = buildViewModel()
        advanceUntilIdle()
        viewModel.onFilterSelected(NotificationFilter.PROMO)
        advanceUntilIdle()

        val items = viewModel.uiState.value.groups.flatMap { it.items }
        assertEquals(listOf("promo"), items.map { it.notification.id })
    }

    @Test
    fun filterPersonal_showsOnlyPersonalItems() = runTest {
        repository.items.value = listOf(
            notification("personal", category = NotificationCategory.PERSONAL),
            notification("promo", category = NotificationCategory.PROMO)
        )

        viewModel = buildViewModel()
        advanceUntilIdle()
        viewModel.onFilterSelected(NotificationFilter.PERSONAL)
        advanceUntilIdle()

        val items = viewModel.uiState.value.groups.flatMap { it.items }
        assertEquals(listOf("personal"), items.map { it.notification.id })
    }

    @Test
    fun clickingItem_marksItRead() = runTest {
        val item = notification("a")
        repository.items.value = listOf(item)

        viewModel = buildViewModel()
        advanceUntilIdle()
        viewModel.onItemClicked(item)
        advanceUntilIdle()

        assertEquals(listOf("a"), repository.markedRead)
        assertEquals(0, viewModel.uiState.value.unreadCount)
    }

    @Test
    fun clickingItemWithKnownScreen_emitsDeepLink() = runTest {
        val item = notification("a", screen = "promo-detail")
        repository.items.value = listOf(item)

        viewModel = buildViewModel()
        advanceUntilIdle()

        val events = mutableListOf<NotificationUiEvent>()
        val job = launch { viewModel.uiEvent.collect { events += it } }

        viewModel.onItemClicked(item)
        advanceUntilIdle()
        job.cancel()

        assertTrue(events.any { it is NotificationUiEvent.OpenDeepLink && it.screen == "promo-detail" })
    }

    @Test
    fun clickingItemWithUnknownScreen_emitsNoDeepLink() = runTest {
        val item = notification("a", screen = "screen-tidak-dikenal")
        repository.items.value = listOf(item)

        viewModel = buildViewModel()
        advanceUntilIdle()

        val events = mutableListOf<NotificationUiEvent>()
        val job = launch { viewModel.uiEvent.collect { events += it } }

        viewModel.onItemClicked(item)
        advanceUntilIdle()
        job.cancel()

        assertFalse(events.any { it is NotificationUiEvent.OpenDeepLink })
    }

    @Test
    fun deleteClicked_removesItem() = runTest {
        val item = notification("a")
        repository.items.value = listOf(item)

        viewModel = buildViewModel()
        advanceUntilIdle()
        viewModel.onDeleteClicked(item)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.groups.single().items.single().isExiting)
        viewModel.onExitFinished(item.id)
        assertEquals(listOf("a"), repository.deleted)
        assertTrue(viewModel.uiState.value.isEmpty)
    }

    @Test
    fun markAllRead_resetsUnreadCount() = runTest {
        repository.items.value = listOf(notification("a"), notification("b"))

        viewModel = buildViewModel()
        advanceUntilIdle()
        viewModel.onMarkAllReadClicked()
        advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.unreadCount)
    }

    @Test
    fun deleteAll_requiresConfirmationFirst() = runTest {
        repository.items.value = listOf(notification("a"))

        viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onDeleteAllClicked()
        assertTrue(viewModel.uiState.value.showDeleteAllDialog)

        viewModel.onDeleteAllDismissed()
        assertFalse(viewModel.uiState.value.showDeleteAllDialog)
        assertTrue(repository.deletedAll.isEmpty())
    }

    @Test
    fun deleteAllConfirmed_clearsInbox() = runTest {
        repository.items.value = listOf(notification("a"))

        viewModel = buildViewModel()
        advanceUntilIdle()
        viewModel.onDeleteAllClicked()
        viewModel.onDeleteAllConfirmed()
        advanceUntilIdle()

        assertEquals(1, repository.deletedAll.size)
        assertTrue(viewModel.uiState.value.isEmpty)
    }

    @Test
    fun permissionBannerVisibility_followsScreenArgument() = runTest {
        viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onPermissionBannerVisibilityChanged(true)
        assertTrue(viewModel.uiState.value.showPermissionBanner)

        viewModel.onPermissionBannerVisibilityChanged(false)
        assertFalse(viewModel.uiState.value.showPermissionBanner)
    }

    @Test
    fun init_requestsServerRefreshOnce() = runTest {
        viewModel = buildViewModel()
        advanceUntilIdle()

        assertEquals(1, repository.refreshCount)
    }

    @Test
    fun init_whenServerRefreshFails_stillShowsCachedItems() = runTest {
        repository.failRefresh = true
        repository.items.value = listOf(notification("cached"))

        viewModel = buildViewModel()
        advanceUntilIdle()

        val items = viewModel.uiState.value.groups.flatMap { it.items }
        assertEquals(listOf("cached"), items.map { it.notification.id })
    }

    @Test
    fun slowDelete_hidesRowAfterExitAndIgnoresDuplicateSwipe() = runTest {
        val item = notification("a")
        repository.items.value = listOf(item)
        repository.deleteGate = kotlinx.coroutines.CompletableDeferred()
        viewModel = buildViewModel()
        advanceUntilIdle()
        viewModel.onDeleteClicked(item)
        viewModel.onDeleteClicked(item)
        advanceUntilIdle()
        viewModel.onExitFinished(item.id)
        assertTrue(viewModel.uiState.value.isEmpty)
        assertEquals(listOf("a"), repository.deleted)
        repository.deleteGate?.complete(Unit)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isEmpty)
    }

    @Test
    fun failedDelete_restoresSwipeAndRow() = runTest {
        val item = notification("a")
        repository.items.value = listOf(item)
        viewModel = buildViewModel()
        advanceUntilIdle()
        repository.failDelete = true
        viewModel.onDeleteClicked(item)
        advanceUntilIdle()
        val row = viewModel.uiState.value.groups.single().items.single()
        assertFalse(row.isExiting)
        assertEquals(1, row.swipeAttempt)
        assertTrue(viewModel.uiEvent.first() is NotificationUiEvent.ShowMessage)
    }

    private class FakeInboxRepository : NotificationInboxRepository {
        var deleteGate: kotlinx.coroutines.CompletableDeferred<Unit>? = null
        var failDelete = false
        var failRefresh = false
        val items = MutableStateFlow<List<AppNotification>>(emptyList())
        val markedRead = mutableListOf<String>()
        val deleted = mutableListOf<String>()
        val deletedAll = mutableListOf<Unit>()

        var refreshCount = 0

        override fun observeNotifications(): Flow<List<AppNotification>> = items

        override suspend fun refreshNotifications() {
            refreshCount++
            if (failRefresh) error("backend belum tersedia")
        }

        override suspend fun addNotification(notification: AppNotification): Boolean {
            if (items.value.any { it.id == notification.id }) return false
            items.value = items.value + notification
            return true
        }

        override suspend fun markAsRead(id: String) {
            markedRead += id
            items.value = items.value.map { if (it.id == id) it.copy(isRead = true) else it }
        }

        override suspend fun markAllAsRead() {
            items.value = items.value.map { it.copy(isRead = true) }
        }

        override suspend fun deleteNotification(id: String) {
            deleted += id
            deleteGate?.await()
            if (failDelete) error("delete failed")
            items.value = items.value.filterNot { it.id == id }
        }

        override suspend fun deleteAll() {
            deletedAll += Unit
            items.value = emptyList()
        }

        override suspend fun clear() {
            items.value = emptyList()
        }

        override suspend fun unreadCount(): Int = items.value.count { !it.isRead }
    }
}