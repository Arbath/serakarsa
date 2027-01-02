package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.core.designsystem.theme.iconColors

@Composable
fun SerakarsaChip(
    text: String,
    modifier: Modifier = Modifier,
    onSurfaceColor: Color = MaterialTheme.colorScheme.onSurface,
    surfaceColor: Color = MaterialTheme.colorScheme.iconColors(IconRole.Action).background,
    suffixIcon: @Composable (() -> Unit)? = null,
    prefixIcon: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .border(
                shape = CircleShape,
                width = 1.dp,
                color = surfaceColor.copy(alpha = 0.2f)
            )
            .background(
                color = surfaceColor,
                shape = CircleShape
            )
            .padding(
                horizontal = Dimensions.itemGap, vertical = Dimensions.smallGap
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensions.smallGap)
    ) {
        prefixIcon?.invoke()
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = onSurfaceColor
        )
        suffixIcon?.invoke()
    }
}