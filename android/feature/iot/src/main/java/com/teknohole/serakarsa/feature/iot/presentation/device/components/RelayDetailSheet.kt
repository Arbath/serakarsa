package com.teknohole.serakarsa.feature.iot.presentation.device.components

import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsEdit
import com.teknohole.serakarsa.core.common.utils.toFormattedString
import java.util.Date
import java.time.Instant

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.teknohole.serakarsa.core.designsystem.components.bottomsheet.NavigableBottomSheet
import com.teknohole.serakarsa.core.designsystem.components.bottomsheet.rememberSheetNavigator
import com.teknohole.serakarsa.core.domain.model.iot.IotRelay
import com.teknohole.serakarsa.feature.iot.presentation.device.RelayEditState
import com.teknohole.serakarsa.feature.iot.presentation.device.RelayEditor
import com.teknohole.serakarsa.feature.iot.presentation.device.RelayField

private fun String.localTime() = runCatching {
    Date.from(Instant.parse(this)).toFormattedString()
}.getOrDefault(this)

private enum class Page(val field: RelayField?) {
    Detail(null), Name(RelayField.Name), Description(RelayField.Description)
}

private fun IotRelay.value(field: RelayField) = if (field == RelayField.Name) name else description

@Composable
fun RelayDetailSheet(state: RelayEditState, editor: RelayEditor) {
    val relay = state.relay
    val nav = rememberSheetNavigator(Page.Detail)
    var input by rememberSaveable(relay.id) { mutableStateOf("") }
    val field = nav.page.field
    LaunchedEffect(state.revision) { if (state.revision > 0) nav.back() }
    NavigableBottomSheet(
        navigator = nav,
        title = { it.field?.let { field -> "Edit ${field.label}" } ?: "Detail Relay" },
        onDismiss = editor::close,
        dirty = field != null && input != relay.value(field),
        busy = state.saving
    ) { page ->
        val editing = page.field
        if (editing == null) {
            Text("${relay.relay}  /  ${if (relay.status) "Aktif" else "Nonaktif"}",
                color = MaterialTheme.colorScheme.primary)
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (state.error != null) {
                TextButton(onClick = { editor.open(relay) }) { Text("Muat ulang detail") }
            }
            Page.entries.forEach { target ->
                val item = target.field ?: return@forEach
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.label, style = MaterialTheme.typography.labelMedium)
                        Text(relay.value(item).ifBlank { "Belum diisi" })
                    }
                    IconButton(enabled = !state.loading, onClick = {
                        input = relay.value(item)
                        nav.navigate(target)
                    }) { Icon(MaterialSymbolsEdit, "Edit ${item.label}", tint = MaterialTheme.colorScheme.primary) }
                }
                HorizontalDivider()
            }
            relay.lastOnlineAt?.let { Text("Terakhir online  ${it.localTime()}") }
            relay.lastOfflineAt?.let { Text("Terakhir offline  ${it.localTime()}") }
            relay.updatedAt?.let { Text("Diperbarui  ${it.localTime()}") }
        } else {
            val valid = editing.valid(input)
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(editing.label) },
                singleLine = editing == RelayField.Name,
                minLines = if (editing == RelayField.Name) 1 else 3,
                isError = !valid,
                supportingText = {
                    Text("${input.codePointCount(0, input.length)}/${editing.limit}")
                }
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = valid && !state.saving && input.trim() != relay.value(editing),
                onClick = { editor.save(editing, input) }
            ) { Text(if (state.saving) "Menyimpan..." else "Simpan") }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}
