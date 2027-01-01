package com.teknohole.serakarsa.feature.notification.domain.usecase

import com.teknohole.serakarsa.core.domain.repository.NotificationInboxRepository
import javax.inject.Inject

class RefreshNotificationsUseCase @Inject constructor(
    private val repository: NotificationInboxRepository
) {
    suspend operator fun invoke() = repository.refreshNotifications()
}