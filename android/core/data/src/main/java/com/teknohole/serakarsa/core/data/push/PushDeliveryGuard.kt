package com.teknohole.serakarsa.core.data.push

import com.teknohole.serakarsa.core.datastore.AuthPreferences
import com.teknohole.serakarsa.core.datastore.PushPreferences
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import com.teknohole.serakarsa.core.domain.model.notification.PushTopic
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

class PushDeliveryGuard @Inject constructor(
    private val auth: AuthPreferences,
    private val push: PushPreferences
) {
    suspend fun deliver(
        category: NotificationCategory,
        data: Map<String, String>,
        from: String?,
        action: suspend (String) -> Unit
    ) {
        val session = auth.session.first()
        val id = session.id ?: return
        if (!session.acceptsPush) return
        auth.sessionLock.withLock {
            if (auth.session.first() != session) return
            val owner = push.getRegisteredUserId() ?: return
            val topic = from?.takeIf { it.startsWith("/topics/") }?.removePrefix("/topics/")
            val target = data["user_id"] ?: data["recipient_id"]
            if (!matchesRecipient(owner, category, target, topic)) return
            action(id)
        }
    }
}

internal fun matchesRecipient(
    owner: String,
    category: NotificationCategory,
    target: String?,
    topic: String?
): Boolean {
    if (owner.isBlank() || (target != null && target != owner)) return false
    if (topic != null && topic != owner && topic !in PushTopic.defaultTopics()) return false
    return category != NotificationCategory.PERSONAL || target == owner || topic == owner
}
