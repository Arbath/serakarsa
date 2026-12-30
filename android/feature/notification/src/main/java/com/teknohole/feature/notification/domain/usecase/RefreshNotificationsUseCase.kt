package com.teknohole.feature.notification.domain.usecase

import com.teknohole.core.domain.repository.NotificationInboxRepository
import javax.inject.Inject

class RefreshNotificationsUseCase @Inject constructor(
    private val repository: NotificationInboxRepository
) {
    suspend operator fun invoke() = repository.refreshNotifications()
}