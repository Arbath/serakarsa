package com.teknohole.serakarsa.core.designsystem.components.iot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBoxIcon
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.core.designsystem.theme.cardTitle

@Composable
fun IotSensorItemCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    data: String,
    isEnabled: Boolean = true
) {
    val titleTextColor =
        if (isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline


    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)

            .background(color = MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SerakarsaBoxIcon(
            icon,
            contentDescription = null,
            role = if (isEnabled) IconRole.Action else IconRole.Neutral,
            iconSize = 18.dp,
            containerSize = 32.dp
        )
        Column {
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(data, style = MaterialTheme.typography.cardTitle, color = titleTextColor)
        }
    }
}