package com.teknohole.serakarsa.feature.iot.presentation.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme

@Composable
fun IotScheduleStatusToggle(
    value: Boolean,
    onToggle: (Boolean) -> Unit,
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

        Box(
            modifier = Modifier
                .weight(1f)
                .clip(MaterialTheme.shapes.small)
                .background(
                    color = if (value) MaterialTheme.colorScheme.primary else Color.Transparent
                )
                .selectable(
                    selected = value,
                    role = Role.RadioButton,
                    onClick = {
                        onToggle(true)
                    }
                )
                .heightIn(min = Dimensions.touchTarget)
                .padding(vertical = Dimensions.itemGap)
        ) {
            Text(
                text = "NYALAKAN",
                style = MaterialTheme.typography.labelLarge,
                color = if (value) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(MaterialTheme.shapes.small)
                .background(
                    color = if (!value) MaterialTheme.colorScheme.error else Color.Transparent
                )
                .selectable(
                    selected = value,
                    role = Role.RadioButton,
                    onClick = {
                        onToggle(false)
                    }
                )
                .heightIn(min = Dimensions.touchTarget)
                .padding(vertical = Dimensions.itemGap)
        ) {
            Text(
                text = "MATIKAN",
                style = MaterialTheme.typography.labelLarge,
                color = if (!value) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SerakarsaSegmentedTabPreview() {
    SerakarsaTheme {
        Column(Modifier.padding(10.dp)) {
            IotScheduleStatusToggle(
                value = true,
                onToggle = {}
            )
            Spacer(Modifier.size(10.dp))
            IotScheduleStatusToggle(
                value = false,
                onToggle = {}
            )
        }
    }
}
