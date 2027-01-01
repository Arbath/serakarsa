package com.teknohole.serakarsa.feature.iot.presentation.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaShimmerPlaceholder
import com.teknohole.serakarsa.core.designsystem.components.iot.IotDeviceSensorDHT22ItemSkeleton
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress

@Composable
fun IotDeviceItemSkeleton(
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier
) {
    val shimmerBaseColor = MaterialTheme.colorScheme.surfaceContainerHigh
    SerakarsaCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                SerakarsaShimmerPlaceholder(
                    shimmerProgress,
                    shape = MaterialTheme.shapes.large,
                    baseColor = shimmerBaseColor,
                    modifier = Modifier.size(44.dp),
                )
                Spacer(Modifier.size(14.dp))
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SerakarsaShimmerPlaceholder(
                            shimmerProgress,
                            baseColor = shimmerBaseColor,
                            modifier = Modifier
                                .height(18.dp)
                                .width(110.dp)
                        )
                        SerakarsaShimmerPlaceholder(
                            shimmerProgress, baseColor = shimmerBaseColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    SerakarsaShimmerPlaceholder(
                        shimmerProgress, baseColor = shimmerBaseColor,
                        modifier = Modifier
                            .height(10.dp)
                            .width(60.dp)
                    )

                }
                SerakarsaShimmerPlaceholder(
                    shimmerProgress, baseColor = shimmerBaseColor,
                    modifier = Modifier
                        .height(20.dp)
                        .width(75.dp)
                )

            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "FITUR PERANGKAT",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(count = 3, key = { it }) {
                        SerakarsaShimmerPlaceholder(
                            shimmerProgress, baseColor = shimmerBaseColor,
                            modifier = Modifier
                                .height(18.dp)
                                .width(100.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "SENSOR PREVIEW",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SerakarsaShimmerPlaceholder(
                        shimmerProgress, baseColor = shimmerBaseColor,
                        modifier = Modifier
                            .height(18.dp)
                            .width(65.dp)
                    )

                }
                IotDeviceSensorDHT22ItemSkeleton(
                    shimmerProgress
                )
            }
            SerakarsaShimmerPlaceholder(
                shimmerProgress, baseColor = shimmerBaseColor,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun IotDeviceItemActiveSkeletonLight() {
    SerakarsaTheme {
        val shimmerProgress = rememberShimmerProgress()
        Box(Modifier.padding(10.dp)) {

            IotDeviceItemSkeleton(
                shimmerProgress
            )
        }
    }
}