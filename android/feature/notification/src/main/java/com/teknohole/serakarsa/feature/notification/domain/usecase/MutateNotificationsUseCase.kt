package com.teknohole.serakarsa.feature.notification.domain.usecase

import com.teknohole.serakarsa.core.domain.model.notification.AppNotification
import com.teknohole.serakarsa.core.domain.repository.NotificationInboxRepository
import javax.inject.Inject

class MarkNotificationReadUseCase @Inject constructor(
    private val repository: NotificationInboxRepository
) {
    suspend operator fun invoke(id: String) = repository.markAsRead(id)
}

class MarkAllNotificationsReadUseCase @Inject constructor(
    private val repository: NotificationInboxRepository
) {
    suspend operator fun invoke() = repository.markAllAsRead()
}

class DeleteNotificationUseCase @Inject constructor(
    private val repository: NotificationInboxRepository
) {
    suspend operator fun invoke(id: String) = repository.deleteNotification(id)
}

class DeleteAllNotificationsUseCase @Inject constructor(
    private val repository: NotificationInboxRepository
) {
    suspend operator fun invoke() = repository.deleteAll()
}

class AddNotificationUseCase @Inject constructor(
    private val repository: NotificationInboxRepository
) {
    suspend operator fun invoke(notification: AppNotification): Boolean =
        repository.addNotification(notification)
}