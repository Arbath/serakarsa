package com.teknohole.serakarsa.feature.aichat.presentation.aichat

import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.feature.aichat.domain.model.Approval
import com.teknohole.serakarsa.feature.aichat.domain.model.ApprovalResult
import com.teknohole.serakarsa.feature.aichat.domain.repository.AiChatRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class DecisionState { Pending, Sending, Approved, Rejected, Expired, Unknown }

data class ApprovalCard(
    val action: Approval,
    val state: DecisionState = DecisionState.Pending,
    val result: String = ""
) {
    fun expired(now: Long) = action.expiresAt?.let { it <= now } == true
}

class ApprovalController(
    private val repository: AiChatRepository,
    private val scope: CoroutineScope,
    private val now: () -> Long = System::currentTimeMillis
) {
    private val items = MutableStateFlow<List<ApprovalCard>>(emptyList())
    val cards = items.asStateFlow()
    private val failed = MutableStateFlow(false)
    val refreshFailed = failed.asStateFlow()
    private var fetch: Job? = null
    private var expiration: Job? = null
    // A resolved event and the HTTP response may arrive in either order.
    private val resolved = mutableMapOf<String, ApprovalResult>()

    fun refresh() {
        fetch?.cancel()
        fetch = scope.launch {
            val response = repository.pendingApprovals()
            failed.value = response !is Resource.Success
            if (response !is Resource.Success) return@launch
            val active = response.data.associateBy { it.id }
            val previous = items.value.associateBy { it.action.id }
            val updated = previous.mapValues { (id, card) ->
                when {
                    card.state == DecisionState.Unknown && id in active && !card.expired(now()) ->
                        ApprovalCard(active.getValue(id))
                    card.state != DecisionState.Pending -> card
                    card.expired(now()) -> card.copy(state = DecisionState.Expired)
                    id !in active -> card.copy(state = DecisionState.Unknown)
                    else -> ApprovalCard(active.getValue(id))
                }
            }.toMutableMap()
            active.forEach { (id, action) ->
                if (id !in resolved && id !in updated) updated[id] = ApprovalCard(action)
            }
            items.value = updated.values.toList()
            scheduleExpiration()
        }
    }

    private fun scheduleExpiration() {
        expiration?.cancel()
        expiration = scope.launch {
            while (true) {
                val time = now()
                items.value = items.value.map {
                    if (it.state == DecisionState.Pending && it.expired(time))
                        it.copy(state = DecisionState.Expired) else it
                }
                val next = items.value.filter { it.state == DecisionState.Pending }
                    .mapNotNull { it.action.expiresAt }.minOrNull() ?: break
                delay((next - time).coerceAtLeast(1L))
            }
        }
    }

    private fun change(id: String, state: DecisionState, result: String = "") {
        items.value = items.value.map {
            if (it.action.id == id) it.copy(state = state, result = result) else it
        }
    }

    fun clearHistory() {
        fetch?.cancel()
        expiration?.cancel()
        items.value = emptyList()
        resolved.clear()
        failed.value = false
    }

    fun receive(result: ApprovalResult) {
        val state = when (result.status) {
            "approved" -> DecisionState.Approved
            "rejected" -> DecisionState.Rejected
            else -> return
        }
        if (result.result.isBlank() && resolved.containsKey(result.id)) return
        resolved[result.id] = result
        change(result.id, state, result.result)
    }

    fun decide(id: String, approve: Boolean) {
        val card = items.value.firstOrNull { it.action.id == id } ?: return
        if (card.state != DecisionState.Pending || id in resolved) return
        if (card.expired(now())) return change(id, DecisionState.Expired)
        change(id, DecisionState.Sending)
        scope.launch {
            when (val response = repository.resolveApproval(id, approve)) {
                is Resource.Success -> receive(response.data)
                else -> if (id !in resolved) change(id, DecisionState.Unknown)
            }
            refresh()
        }
    }
}
