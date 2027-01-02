package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme

@Composable
fun SerakarsaSegmentedTab(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<ImageVector> = emptyList(),
    position: () -> Float = { selectedTabIndex.toFloat() }
) {
    if (tabs.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(colors.primary.copy(alpha = 0.08f))
            .padding(4.dp)
            .selectableGroup()
            .drawBehind {
                val width = size.width / tabs.size
                val progress = position().coerceIn(0f, tabs.lastIndex.toFloat())
                val index = if (layoutDirection == LayoutDirection.Rtl) tabs.lastIndex - progress else progress
                drawRoundRect(
                    color = colors.primary,
                    topLeft = Offset(index * width, 0f),
                    size = Size(width, size.height),
                    cornerRadius = CornerRadius(size.height / 2)
                )
            }
    ) {
        tabs.forEachIndexed { index, title ->
            val selected = selectedTabIndex == index
            val color = if (selected) colors.onPrimary else colors.onSurfaceVariant
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .selectable(selected, role = Role.Tab, onClick = { onTabSelected(index) })
                    .heightIn(min = Dimensions.touchTarget)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                icons.getOrNull(index)?.let {
                    Icon(it, contentDescription = null, modifier = Modifier.size(18.dp), tint = color)
                }
                Text(title, style = MaterialTheme.typography.labelLarge, color = color)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SerakarsaSegmentedTabPreview() {
    SerakarsaTheme {
        Box(Modifier.padding(10.dp)) {
            SerakarsaSegmentedTab(
                tabs = listOf("Kontrol Manual", "Jadwal Otomatis"),
                selectedTabIndex = 0,
                onTabSelected = {}
            )
        }
    }
}
