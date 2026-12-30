package com.teknohole.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.theme.MyTeknoholeTheme

@Composable
fun MyTeknoholeSegmentedTab(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(
                color = MaterialTheme.colorScheme.surfaceContainer
            )
            .padding(4.dp),
    ) {
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedTabIndex == index

            val tabBackgroundColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                label = "tab_bg_color"
            )

            val textColor =
                if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant

            val itemModifier = Modifier
                .weight(1f)
                .then(
                    if (isSelected) Modifier.shadow(
                        elevation = 2.dp,
                        shape = MaterialTheme.shapes.small
                    ) else Modifier
                )
                .clip(MaterialTheme.shapes.small)
                .background(tabBackgroundColor)
                .clickable { onTabSelected(index) }
                .padding(vertical = 12.dp)

            Box(
                modifier = itemModifier
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = textColor,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MyTeknoholeSegmentedTabPreview() {
    MyTeknoholeTheme {
        Box(Modifier.padding(10.dp)) {
            MyTeknoholeSegmentedTab(
                tabs = listOf("Kontrol Manual", "Jadwal Otomatis"),
                selectedTabIndex = 0,
                onTabSelected = {}
            )
        }
    }
}

@Preview(
    showBackground = true
)
@Composable
fun MyTeknoholeSegmentedTabPreviewDark() {
    MyTeknoholeTheme(
        darkTheme = true
    ) {
        Box(Modifier.padding(10.dp)) {
            MyTeknoholeSegmentedTab(
                tabs = listOf("Tab 1", "Tab 2"),
                selectedTabIndex = 0,
                onTabSelected = {}
            )
        }
    }
}