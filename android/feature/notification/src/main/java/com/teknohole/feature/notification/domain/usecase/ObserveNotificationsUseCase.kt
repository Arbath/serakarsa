package com.teknohole.feature.notification.domain.usecase

import com.teknohole.core.domain.model.notification.AppNotification
import com.teknohole.core.domain.repository.NotificationInboxRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveNotificationsUseCase @Inject constructor(
    private val repository: NotificationInboxRepository
) {
    operator fun invoke(): Flow<List<AppNotification>> = repository.observeNotifications()
}