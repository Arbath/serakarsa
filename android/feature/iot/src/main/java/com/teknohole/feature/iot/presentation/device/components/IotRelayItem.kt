package com.teknohole.feature.iot.presentation.device.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.core.domain.model.iot.DummyIotRelays
import com.teknohole.core.domain.model.iot.IotRelay
import com.teknohole.designsystem.components.MyTeknoholeBoxIcon
import com.teknohole.designsystem.components.MyTeknoholeCard
import com.teknohole.designsystem.icons.MaterialSymbolsValve
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.R as CoreR

@Composable
fun IotRelayItem(
    modifier: Modifier = Modifier,
    relay: IotRelay,
    isLoading: Boolean = false,
    onStatusChange: (Boolean) -> Unit = {}
) {

    Box(modifier = modifier.fillMaxWidth()) {
        MyTeknoholeCard(Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MyTeknoholeBoxIcon(
                    MaterialSymbolsValve,
                    stringResource(CoreR.string.core_cd_icon_relay),
                    iconSize = 24,
                    boxInnerPadding = 20,
                    backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    iconColor = MaterialTheme.colorScheme.primary,
                    borderWidth = 1,
                    shape = MaterialTheme.shapes.large,
                    useBorder = false
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Column {
                        Text(
                            "Relay: ${relay.relay}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            relay.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        relay.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                Switch(
                    checked = relay.status,
                    enabled = !isLoading,
                    onCheckedChange = onStatusChange,
                )

            }
        }
        if (isLoading) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(MaterialTheme.shapes.large)
                    .background(
                        color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.4f)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(32.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 3.dp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IotRelayItemPreview() {
    MyTeknoholeTheme {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DummyIotRelays.forEach { relay ->
                IotRelayItem(
                    relay = relay
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IotRelayItemPreviewDark() {
    MyTeknoholeTheme(
        darkTheme = true
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DummyIotRelays.forEach { relay ->
                IotRelayItem(
                    relay = relay
                )
            }
        }
    }
}