package com.teknohole.serakarsa.feature.iot.presentation.schedule.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.theme.cardTitle
import com.teknohole.serakarsa.core.domain.model.iot.DummyIotRelays
import com.teknohole.serakarsa.core.domain.model.iot.IotRelay

@Composable
fun IotSelectableRelayItem(
    relay: IotRelay,
    isSelected: Boolean,
    onRelaySelected: (IotRelay) -> Unit,
    modifier: Modifier = Modifier,
) {
    SerakarsaCard(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .then(
                if (isSelected) Modifier.border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = MaterialTheme.shapes.medium
                ) else Modifier
            )
            .selectable(
                selected = isSelected,
                role = Role.Checkbox,
                onClick = { onRelaySelected(relay) }
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = null,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Dimensions.smallGap)
            ) {
                Column {
                    Text(
                        "Relay: ${relay.relay}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        relay.name,
                        style = MaterialTheme.typography.cardTitle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    relay.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SerakarsaChip(
                text = if (isSelected) "Terpilih" else "Tidak Terpilih",
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IotSelectableRelayItemPreview() {
    SerakarsaTheme {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IotSelectableRelayItem(
                relay = DummyIotRelays[0],
                isSelected = true,
                onRelaySelected = { }
            )
            IotSelectableRelayItem(
                relay = DummyIotRelays[0],
                isSelected = false,
                onRelaySelected = { }
            )
        }
    }
}
