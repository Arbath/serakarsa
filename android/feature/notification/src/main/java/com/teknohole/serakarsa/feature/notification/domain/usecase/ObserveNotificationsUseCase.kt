package com.teknohole.serakarsa.feature.notification.domain.usecase

import com.teknohole.serakarsa.core.domain.model.notification.AppNotification
import com.teknohole.serakarsa.core.domain.repository.NotificationInboxRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveNotificationsUseCase @Inject constructor(
    private val repository: NotificationInboxRepository
) {
    operator fun invoke(): Flow<List<AppNotification>> = repository.observeNotifications()
}