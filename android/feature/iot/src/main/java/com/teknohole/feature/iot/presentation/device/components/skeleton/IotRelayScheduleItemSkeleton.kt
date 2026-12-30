package com.teknohole.feature.iot.presentation.device.components.skeleton

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.components.MyTeknoholeCard
import com.teknohole.designsystem.components.MyTeknoholeShimmerPlaceholder
import com.teknohole.designsystem.icons.MaterialSymbolsMoreVert
import com.teknohole.designsystem.icons.MaterialSymbolsSchedule
import com.teknohole.designsystem.icons.MaterialSymbolsTimelapse
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.rememberShimmerProgress
import com.teknohole.feature.iot.domain.model.DummyIotRelaysSchedule
import com.teknohole.feature.iot.presentation.device.components.IotRelaysScheduleItem
import com.teknohole.designsystem.R as CoreR

@Composable
fun IotRelaysScheduleItemSkeleton(
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        MyTeknoholeCard(modifier.fillMaxWidth()) {
            Column {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        MaterialSymbolsSchedule,
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.size(width = 75.dp, height = 20.dp)
                    )
                }
                Spacer(Modifier.size(6.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.size(width = 85.dp, height = 40.dp)
                    )
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.size(width = 30.dp, height = 20.dp)
                    )
                }
                Spacer(Modifier.size(10.dp))
                MyTeknoholeShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.size(width = 120.dp, height = 22.dp)
                )
                Spacer(Modifier.size(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        MaterialSymbolsTimelapse,
                        null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.size(width = 75.dp, height = 16.dp)
                    )
                }
                Spacer(Modifier.size(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(6) {
                        MyTeknoholeShimmerPlaceholder(
                            shimmerProgress,
                            baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.size(width = 40.dp, height = 22.dp)
                        )
                    }
                }
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Relay Target:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            repeat(3) {
                                MyTeknoholeShimmerPlaceholder(
                                    shimmerProgress,
                                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = MaterialTheme.shapes.large,
                                    modifier = Modifier.size(width = 35.dp, height = 20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        Box(
            Modifier
                .matchParentSize()
                .padding(8.dp)
        ) {
            Icon(
                MaterialSymbolsMoreVert,
                contentDescription = stringResource(CoreR.string.core_cd_btn_more),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IotRelayItemPreview() {
    MyTeknoholeTheme {
        val shimmerProgress = rememberShimmerProgress()
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            IotRelaysScheduleItemSkeleton(
                shimmerProgress = shimmerProgress,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IotRelaysSchedulePreviewDark() {
    MyTeknoholeTheme(
        darkTheme = true
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DummyIotRelaysSchedule.forEach { schedule ->
                IotRelaysScheduleItem(
                    schedule = schedule
                )
            }
        }
    }
}