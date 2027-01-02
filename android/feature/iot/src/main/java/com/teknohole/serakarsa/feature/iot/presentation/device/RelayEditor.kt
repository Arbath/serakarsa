package com.teknohole.serakarsa.feature.iot.presentation.device

import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.model.iot.IotRelay
import com.teknohole.serakarsa.core.domain.repository.GlobalIotManagerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class RelayField(val key: String, val label: String, val limit: Int) {
    Name("name", "Nama", 50),
    Description("description", "Deskripsi", 255);

    fun valid(value: String) = (this != Name || value.isNotBlank()) &&
        value.codePointCount(0, value.length) <= limit
}

data class RelayEditState(
    val relay: IotRelay,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val revision: Int = 0
)

class RelayEditor(
    private val deviceId: String,
    private val repository: GlobalIotManagerRepository,
    private val scope: CoroutineScope,
    private val onSaved: (IotRelay) -> Unit
) {
    private val current = MutableStateFlow<RelayEditState?>(null)
    val state = current.asStateFlow()
    private var load: Job? = null

    fun open(item: IotRelay) {
        if (current.value?.saving == true) return
        load?.cancel()
        val initial = RelayEditState(item, loading = true)
        current.value = initial
        load = scope.launch {
            val result = repository.getRelay(deviceId, item.id)
            if (current.value !== initial) return@launch
            current.value = if (result is Resource.Success) RelayEditState(result.data)
            else RelayEditState(item, error = "Gagal memuat detail terbaru.")
        }
    }

    fun close() {
        if (current.value?.saving == true) return
        load?.cancel()
        current.value = null
    }

    fun save(field: RelayField, input: String) {
        val before = current.value ?: return
        if (before.saving || before.loading || !field.valid(input)) return
        current.value = before.copy(saving = true, error = null)
        scope.launch {
            val changes = mapOf(field.key to input.trim())
            val result = repository.updateRelay(deviceId, before.relay.id, changes)
            if (result is Resource.Success) {
                onSaved(result.data)
                current.value = RelayEditState(result.data, revision = before.revision + 1)
            } else {
                current.value = before.copy(error = "Gagal menyimpan perubahan. Coba lagi.")
            }
        }
    }
}
