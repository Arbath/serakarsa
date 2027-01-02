package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsCheck
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsWarning
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.AiToolActivity
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.AiToolStatus

@Composable
internal fun AiToolActivityChip(activity: AiToolActivity, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val tint = when (activity.status) {
        AiToolStatus.Failed -> colors.error
        AiToolStatus.Unconfirmed -> colors.onSurfaceVariant
        else -> colors.primary
    }
    Surface(modifier = modifier, shape = CircleShape, color = tint.copy(alpha = 0.09f), contentColor = tint) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val icon = Modifier.size(14.dp)
            when (activity.status) {
                AiToolStatus.Running -> CircularProgressIndicator(icon, color = tint, strokeWidth = 2.dp)
                AiToolStatus.Success -> Icon(MaterialSymbolsCheck, "Berhasil", icon)
                AiToolStatus.Failed -> Icon(MaterialSymbolsWarning, "Gagal", icon)
                AiToolStatus.Unconfirmed -> Unit
            }
            Text(activity.label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
