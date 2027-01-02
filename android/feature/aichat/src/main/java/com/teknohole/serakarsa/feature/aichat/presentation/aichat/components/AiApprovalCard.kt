package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.ApprovalCard
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.DecisionState

@Composable
fun ApprovalTray(
    cards: List<ApprovalCard>,
    failed: Boolean,
    onRetry: () -> Unit,
    onDecision: (String, Boolean) -> Unit
) {
    if (cards.isEmpty() && !failed) return
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        Column(
            Modifier.heightIn(max = minOf(248.dp, maxHeight * 0.42f)).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (failed) TextButton(onClick = onRetry) { Text("Gagal memuat persetujuan. Coba lagi") }
            cards.forEach { item ->
                key(item.action.id) { AiApprovalCard(item, onDecision, compact = true) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiApprovalCard(
    item: ApprovalCard,
    onDecision: (String, Boolean) -> Unit,
    compact: Boolean = false
) {
    val action = item.action
    val pending = item.state == DecisionState.Pending
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    var expanded by rememberSaveable(action.id) { mutableStateOf(!compact) }
    val label = when (item.state) {
        DecisionState.Pending -> "Menunggu persetujuan"
        DecisionState.Sending -> "Memproses keputusan..."
        DecisionState.Approved -> "Disetujui"
        DecisionState.Rejected -> "Ditolak"
        DecisionState.Expired -> "Kedaluwarsa"
        DecisionState.Unknown -> "Hasil belum diketahui"
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (pending) Color(0xFFFFFAEE) else colors.surfaceContainerLow,
        border = BorderStroke(1.dp, if (pending) Color(0xFFE8BC60) else colors.outlineVariant)
    ) {
        Column(
            Modifier.animateContentSize().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(label, style = typography.labelLarge, color = if (pending) Color(0xFF874500) else colors.primary)
            Text(action.summary, style = typography.bodyMedium, maxLines = if (expanded) Int.MAX_VALUE else 2)
            if (expanded) {
                action.details.forEach { (field, value) ->
                    Text("$field  $value", style = typography.bodySmall)
                }
                Text("#" + action.id.take(8), style = typography.labelSmall, color = colors.onSurfaceVariant)
                if (pending) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = { onDecision(action.id, true) }) { Text("Setujui & Jalankan") }
                        OutlinedButton(onClick = { onDecision(action.id, false) }) {
                            Text("Tolak", color = colors.error)
                        }
                    }
                }
            }
            if (item.result.isNotBlank()) Text(item.result, style = typography.bodyMedium)
            if (compact) TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Ringkas" else "Lihat detail")
            }
        }
    }
}
