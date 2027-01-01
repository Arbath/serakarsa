package com.teknohole.serakarsa.feature.iot.presentation.device.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.utils.dataOrNull
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaEmptyState
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaShimmerPlaceholder
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsSchedule
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress
import com.teknohole.serakarsa.feature.iot.domain.model.DummyIotRelaysSchedule
import com.teknohole.serakarsa.feature.iot.domain.model.IotRelaysSchedule
import com.teknohole.serakarsa.feature.iot.presentation.device.components.skeleton.IotRelaysScheduleItemSkeleton
import com.teknohole.serakarsa.feature.iot.R as IotR

@Composable
fun IotRelayScheduleControl(
    schedulesUiState: UiResource<List<IotRelaysSchedule>>,
    shimmerProgress: State<Float>,
    onRelaysScheduleRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    onDeleteSchedule: (String) -> Unit = {},
    onNavigateToScheduleForm: (scheduleId: String) -> Unit = {}
) {
    Column(modifier) {
        val schedules = schedulesUiState.dataOrNull()
        val schedulesCount = schedules?.size
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "DAFTAR JADWAL",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (schedulesCount != null) {
                SerakarsaChip(
                    text = "$schedulesCount Jadwal"
                )
            } else if (schedulesUiState is UiResource.Loading) {
                SerakarsaShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(height = 18.dp, width = 60.dp)
                )
            }
        }
        PullToRefreshBox(
            isRefreshing = schedulesUiState is UiResource.Loading && schedulesUiState.previousData != null,
            onRefresh = onRelaysScheduleRefresh
        ) {
            when {
                schedules == null -> {
                    when (schedulesUiState) {
                        is UiResource.Error -> {
                            Text(
                                text = schedulesUiState.message.asString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        is UiResource.Loading -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Spacer(Modifier.size(1.dp))
                                repeat(3) {
                                    IotRelaysScheduleItemSkeleton(
                                        shimmerProgress
                                    )
                                }
                            }
                        }

                        is UiResource.Success -> Unit
                    }
                }

                schedules.isEmpty() -> {
                    SerakarsaEmptyState(
                        icon = MaterialSymbolsSchedule,
                        title = stringResource(IotR.string.iot_schedule_empty),
                        description = stringResource(IotR.string.iot_schedule_hint),
                        compact = true
                    )
                }

                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Spacer(Modifier.size(1.dp))
                        }
                        items(items = schedules, key = { it.id }) { schedule ->
                            IotRelaysScheduleItem(schedule = schedule, onDeleteClick = {
                                onDeleteSchedule(schedule.id)
                            }, onNavigateToScheduleForm = onNavigateToScheduleForm)
                        }
                    }
                }
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
private fun IotScheduleControlPreview() {
    SerakarsaTheme {
        Box(Modifier.padding(10.dp)) {
            IotRelayScheduleControl(
                schedulesUiState = createDummyScheduleUiState(),
                shimmerProgress = rememberShimmerProgress(),
                onRelaysScheduleRefresh = {}
            )
        }
    }
}

fun createDummyScheduleUiState(): UiResource<List<IotRelaysSchedule>> {
    return UiResource.Success(
        data = DummyIotRelaysSchedule
    )
}
