package com.teknohole.serakarsa.feature.iot.presentation.device.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.utils.dataOrNull
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaEmptyState
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaShimmerPlaceholder
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsToggleOn
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.core.domain.model.iot.IotRelay
import com.teknohole.serakarsa.feature.iot.presentation.device.components.skeleton.IotRelayItemSkeleton
import com.teknohole.serakarsa.feature.iot.R as IotR

@Composable
fun IotRelayControl(
    relaysUiState: UiResource<List<IotRelay>>,
    shimmerProgress: State<Float>,
    onRelaysRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    updatingRelays: Set<String> = emptySet(),
    onToggleRelay: (relay: String, status: Boolean) -> Unit = { _, _ -> }
) {
    Column(modifier) {
        val relays = relaysUiState.dataOrNull()
        val relaysCount = relays?.size
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "DAFTAR RELAY",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (relaysCount != null) {

                SerakarsaChip(
                    text = "$relaysCount Relay"
                )
            } else if (relaysUiState is UiResource.Loading) {
                SerakarsaShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(height = 18.dp, width = 60.dp)
                )
            }
        }
        PullToRefreshBox(
            isRefreshing = relaysUiState is UiResource.Loading && relaysUiState.previousData != null,
            onRefresh = onRelaysRefresh
        ) {
            when {
                relays == null -> {
                    when (relaysUiState) {
                        is UiResource.Error -> {
                            Text(
                                text = relaysUiState.message.asString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        is UiResource.Loading -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Spacer(Modifier.size(1.dp))
                                repeat(3) {
                                    IotRelayItemSkeleton(
                                        shimmerProgress
                                    )
                                }
                            }
                        }

                        is UiResource.Success -> Unit
                    }
                }

                relays.isEmpty() -> {
                    SerakarsaEmptyState(
                        icon = MaterialSymbolsToggleOn,
                        title = stringResource(IotR.string.iot_relay_empty),
                        description = stringResource(IotR.string.iot_relay_hint),
                        compact = true
                    )
                }

                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Spacer(Modifier.size(1.dp))
                        }
                        items(items = relays, key = { it.id }) { relay ->
                            IotRelayItem(
                                relay = relay,
                                isLoading = relay.relay in updatingRelays,
                                onStatusChange = { newStatus ->
                                    onToggleRelay(
                                        relay.relay,
                                        newStatus
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
