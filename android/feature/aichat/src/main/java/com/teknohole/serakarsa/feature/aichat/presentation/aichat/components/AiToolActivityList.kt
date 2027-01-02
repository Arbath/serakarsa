package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.AiToolActivity

@Composable
internal fun AiToolActivityList(activities: List<AiToolActivity>, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        activities.forEach { AiToolActivityChip(it) }
    }
}
