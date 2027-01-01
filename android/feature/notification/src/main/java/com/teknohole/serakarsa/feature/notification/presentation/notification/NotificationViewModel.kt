package com.teknohole.serakarsa.feature.notification.presentation.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.notification.AppNotification
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import com.teknohole.serakarsa.core.domain.model.notification.NotificationDeepLink
import com.teknohole.serakarsa.core.domain.model.notification.NotificationSeed
import com.teknohole.serakarsa.feature.notification.BuildConfig
import com.teknohole.serakarsa.feature.notification.R
import com.teknohole.serakarsa.feature.notification.domain.usecase.AddNotificationUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.DeleteAllNotificationsUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.DeleteNotificationUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.MarkAllNotificationsReadUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.MarkNotificationReadUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.ObserveNotificationsUseCase
import com.teknohole.serakarsa.feature.notification.domain.usecase.RefreshNotificationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val observeNotificationsUseCase: ObserveNotificationsUseCase,
    private val markNotificationReadUseCase: MarkNotificationReadUseCase,
    private val markAllNotificationsReadUseCase: MarkAllNotificationsReadUseCase,
    private val deleteNotificationUseCase: DeleteNotificationUseCase,
    private val deleteAllNotificationsUseCase: DeleteAllNotificationsUseCase,
    private val addNotificationUseCase: AddNotificationUseCase,
    private val refreshNotificationsUseCase: RefreshNotificationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<NotificationUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private var allNotifications: List<AppNotification> = emptyList()

    private val pendingDeletes = mutableSetOf<String>()
    private val failedAttempts = mutableMapOf<String, Int>()
    private val exiting = mutableMapOf<String, AppNotification>()

    init {
        observeNotifications()
        refreshFromServer()
        seedSamplesIfEmpty()
    }

    /** Best-effort: kegagalan server tidak mengubah isi inbox lokal. */
    private fun refreshFromServer() = viewModelScope.launch {
        runCatching { refreshNotificationsUseCase() }
    }

    /**
     * Data contoh untuk verifikasi UI tanpa backend. Hanya di build debug dan
     * hanya bila inbox masih kosong.
     */
    private fun seedSamplesIfEmpty() = viewModelScope.launch {
        if (!BuildConfig.DEBUG || allNotifications.isNotEmpty()) return@launch
        NotificationSeed.samples().forEach { addNotificationUseCase(it) }
    }

    private fun observeNotifications() = viewModelScope.launch {
        observeNotificationsUseCase().collect { notifications ->
            allNotifications = notifications
            pendingDeletes.retainAll(notifications.map { it.id }.toSet())
            updateInbox()
        }
    }

    private fun updateInbox(filter: NotificationFilter = _uiState.value.filter) {
        val remaining = allNotifications.filterNot { it.id in pendingDeletes }
        // Keep exiting rows even if local storage emits the updated list immediately.
        val rows = (remaining + exiting.values).distinctBy { it.id }.sortedByDescending { it.receivedAt }
        _uiState.update {
            it.copy(
                filter = filter,
                isLoading = false,
                unreadCount = remaining.count { row -> !row.isRead },
                groups = buildGroups(rows, filter)
            )
        }
    }

    fun onFilterSelected(filter: NotificationFilter) {
        updateInbox(filter)
    }

    fun onPermissionBannerVisibilityChanged(visible: Boolean) {
        _uiState.update { current ->
            if (current.showPermissionBanner == visible) current
            else current.copy(showPermissionBanner = visible)
        }
    }

    fun onItemClicked(notification: AppNotification) = viewModelScope.launch {
        if (!notification.isRead) {
            markNotificationReadUseCase(notification.id)
        }
        NotificationDeepLink.fromScreen(notification.targetScreen)?.let { link ->
            _uiEvent.send(NotificationUiEvent.OpenDeepLink(link.screen))
        }
    }

    fun onDeleteClicked(notification: AppNotification) = viewModelScope.launch {
        val id = notification.id
        if (id in exiting || !pendingDeletes.add(id)) return@launch
        exiting[id] = notification
        updateInbox()
        runCatching { deleteNotificationUseCase(id) }
            .onFailure {
                failedAttempts[id] = (failedAttempts[id] ?: 0) + 1
                pendingDeletes.remove(id)
                exiting.remove(id)
                updateInbox()
                _uiEvent.send(
                    NotificationUiEvent.ShowMessage(
                        UiText.StringResource(R.string.notification_delete_failed)
                    )
                )
            }
    }

    fun onExitFinished(id: String) {
        if (exiting.remove(id) != null) updateInbox()
    }

    fun onMarkAllReadClicked() = viewModelScope.launch {
        runCatching { markAllNotificationsReadUseCase() }
            .onFailure {
                _uiEvent.send(
                    NotificationUiEvent.ShowMessage(
                        UiText.StringResource(R.string.notification_mark_all_failed)
                    )
                )
            }
    }

    fun onDeleteAllClicked() {
        _uiState.update { it.copy(showDeleteAllDialog = true) }
    }

    fun onDeleteAllDismissed() {
        _uiState.update { it.copy(showDeleteAllDialog = false) }
    }

    fun onDeleteAllConfirmed() = viewModelScope.launch {
        _uiState.update { it.copy(showDeleteAllDialog = false) }
        runCatching { deleteAllNotificationsUseCase() }
            .onFailure {
                _uiEvent.send(
                    NotificationUiEvent.ShowMessage(
                        UiText.StringResource(R.string.notification_delete_failed)
                    )
                )
            }
    }

    private fun buildGroups(
        notifications: List<AppNotification>,
        filter: NotificationFilter,
        now: Date = Date()
    ): List<NotificationGroupUiModel> {
        val filtered = filter.category?.let { category ->
            notifications.filter { it.category == category }
        } ?: notifications

        val grouped = filtered.groupBy { bucketOf(it.receivedAt, now) }

        return listOf(
            DateBucket.TODAY to UiText.StringResource(R.string.notification_group_today),
            DateBucket.YESTERDAY to UiText.StringResource(R.string.notification_group_yesterday),
            DateBucket.OLDER to null
        ).mapNotNull { (bucket, label) ->
            val items = grouped[bucket] ?: return@mapNotNull null
            val resolvedLabel = label ?: UiText.DynamicString(
                formatAbsoluteDate(items.first().receivedAt)
            )
            NotificationGroupUiModel(
                label = resolvedLabel,
                items = items.map { notification ->
                    NotificationItemUiModel(
                        notification = notification,
                        swipeAttempt = failedAttempts[notification.id] ?: 0,
                        isExiting = notification.id in exiting,
                        timeLabel = UiText.DynamicString(formatRelativeTime(notification.receivedAt, now))
                    )
                }
            )
        }
    }

    }