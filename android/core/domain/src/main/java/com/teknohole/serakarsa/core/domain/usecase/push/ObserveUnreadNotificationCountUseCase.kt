package com.teknohole.serakarsa.core.domain.usecase.push

import com.teknohole.serakarsa.core.domain.repository.NotificationInboxRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveUnreadNotificationCountUseCase @Inject constructor(
    private val repository: NotificationInboxRepository
) {
    operator fun invoke(): Flow<Int> =
        repository.observeNotifications().map { items -> items.count { !it.isRead } }
}