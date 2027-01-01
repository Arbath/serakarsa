package com.teknohole.serakarsa.core.domain.push

import com.teknohole.serakarsa.core.common.error.AuthError
import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.datastore.NotificationInboxPreferences
import com.teknohole.serakarsa.core.datastore.PushPreferences
import com.teknohole.serakarsa.core.datastore.model.StoredNotification
import com.teknohole.serakarsa.core.domain.gateway.PushMessagingGateway
import com.teknohole.serakarsa.core.domain.repository.PushRepository
import com.teknohole.serakarsa.core.domain.repository.RegisteredDevice
import com.teknohole.serakarsa.core.domain.repository.UserDevice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.delay

class FakePushMessagingGateway(
    var token: String? = "token-1",
    var getTokenFails: Boolean = false,
    var failSubscribe: Boolean = false,
    var failUnsubscribe: Boolean = false,
    var neverCompletes: Boolean = false
) : PushMessagingGateway {

    val subscribed = mutableSetOf<String>()
    val calls = mutableListOf<String>()

    override suspend fun getToken(): String? {
        calls += "getToken"
        if (neverCompletes) delay(60_000)
        return if (getTokenFails) null else token
    }

    override suspend fun deleteToken(): Boolean {
        calls += "deleteToken"
        if (neverCompletes) delay(60_000)
        token = null
        return true
    }

    override suspend fun subscribeToTopic(topic: String): Boolean {
        calls += "subscribe:$topic"
        if (failSubscribe) return false
        subscribed += topic
        return true
    }

    override suspend fun unsubscribeFromTopic(topic: String): Boolean {
        calls += "unsubscribe:$topic"
        if (failUnsubscribe) return false
        subscribed -= topic
        return true
    }

    override val isAvailable: Boolean = true
}

class FakePushRepository(
    var registerResult: Resource<RegisteredDevice, Error> =
        Resource.Success(RegisteredDevice("device-1")),
    var unregisterResult: Resource<Unit, Error> = Resource.Success(Unit)
) : PushRepository {
    val registeredTokens = mutableListOf<String>()
    val unregisteredIds = mutableListOf<String>()

    override suspend fun registerDevice(token: String): Resource<RegisteredDevice, Error> {
        registeredTokens += token
        return registerResult
    }

    override suspend fun unregisterDevice(deviceId: String): Resource<Unit, Error> {
        unregisteredIds += deviceId
        return unregisterResult
    }

    override suspend fun getUserDevices(): Resource<List<UserDevice>, Error> =
        Resource.Success(emptyList())
}

class InMemoryPushPreferences : PushPreferences {
    var token: String? = null
    var registeredToken: String? = null
    var registeredDeviceId: String? = null
    var registeredUserId: String? = null
    var topics: Set<String> = emptySet()
    var pending: Boolean = false
    var permissionRequested: Boolean = false
    var cleared: Boolean = false

    override suspend fun getToken() = token
    override suspend fun saveToken(token: String?) { this.token = token }
    override suspend fun getRegisteredToken() = registeredToken
    override suspend fun saveRegisteredToken(token: String?) { registeredToken = token }
    override suspend fun getRegisteredDeviceId() = registeredDeviceId
    override suspend fun saveRegisteredDeviceId(deviceId: String?) { registeredDeviceId = deviceId }
    override suspend fun getRegisteredUserId() = registeredUserId
    override suspend fun saveRegisteredUserId(userId: String?) { registeredUserId = userId }
    override suspend fun getSubscribedTopics() = topics
    override suspend fun saveSubscribedTopics(topics: Set<String>) { this.topics = topics }
    override suspend fun isPending() = pending
    override suspend fun setPending(pending: Boolean) { this.pending = pending }
    override suspend fun isPermissionRequested() = permissionRequested
    override suspend fun setPermissionRequested(requested: Boolean) {
        permissionRequested = requested
    }

    override suspend fun clear() {
        cleared = true
        token = null
        registeredToken = null
        registeredDeviceId = null
        registeredUserId = null
        topics = emptySet()
    }
}

class InMemoryInboxPreferences : NotificationInboxPreferences {
    private val state = MutableStateFlow<List<StoredNotification>>(emptyList())
    var cleared = false

    override fun observeNotifications(): Flow<List<StoredNotification>> = state

    override suspend fun getNotifications(): List<StoredNotification> = state.value

    override suspend fun mergeFromServer(notifications: List<StoredNotification>) {
        val serverById = notifications.associateBy { it.id }
        val localOnly = state.value.filterNot { serverById.containsKey(it.id) }
        state.value = (localOnly + serverById.values).sortedByDescending { it.receivedAt }
    }

    override suspend fun addNotification(notification: StoredNotification): Boolean {
        if (state.value.any { it.id == notification.id }) return false
        state.value = (state.value + notification).sortedByDescending { it.receivedAt }
        return true
    }

    override suspend fun markAsRead(id: String) {
        state.value = state.value.map { if (it.id == id) it.copy(isRead = true) else it }
    }

    override suspend fun markAllAsRead() {
        state.value = state.value.map { it.copy(isRead = true) }
    }

    override suspend fun deleteNotification(id: String): Boolean {
        val before = state.value.size
        state.value = state.value.filterNot { it.id == id }
        return state.value.size != before
    }

    override suspend fun deleteAll() { state.value = emptyList() }

    override suspend fun clear() {
        cleared = true
        state.value = emptyList()
    }
}

val successDevice = Resource.Success(RegisteredDevice("device-1"))
val unauthorized: Resource<Unit, Error> = Resource.Error(AuthError.INVALID_CREDENTIAL)