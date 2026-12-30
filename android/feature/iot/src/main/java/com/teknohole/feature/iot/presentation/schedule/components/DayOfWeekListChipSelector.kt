package com.teknohole.feature.iot.presentation.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale


@Composable
fun DayOfWeekListChipSelector(
    modifier: Modifier = Modifier,
    selectedDays: Set<DayOfWeek>,
    onSelectionChange: (Set<DayOfWeek>) -> Unit = {}
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DayOfWeek.entries.toList().forEach { dayOfWeek ->
            val isSelected = dayOfWeek in selectedDays
            Box(
                modifier = Modifier
                    .width(45.dp)
                    .clip(shape = MaterialTheme.shapes.small)
                    .background(color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    .toggleable(
                        value = isSelected,
                        role = Role.Checkbox,
                        onValueChange = {
                            val updateDays = if (isSelected) {
                                selectedDays - dayOfWeek
                            } else {
                                selectedDays + dayOfWeek
                            }
                            onSelectionChange(updateDays)
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Text(
                    dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("id", "ID")),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal),
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DayOfWeekListChipPreview() {
    MyTeknoholeTheme {
        Box(Modifier.padding(10.dp)) {
            DayOfWeekListChipSelector(selectedDays = setOf(DayOfWeek.SUNDAY, DayOfWeek.MONDAY))

        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DayOfWeekListChipPreviewDark() {
    MyTeknoholeTheme(darkTheme = true) {
        Box(Modifier
            .background(color = MaterialTheme.colorScheme.background)
            .padding(10.dp)) {
            DayOfWeekListChipSelector(selectedDays = setOf(DayOfWeek.SUNDAY, DayOfWeek.MONDAY))
        }
    }
}