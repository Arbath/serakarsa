package com.teknohole.feature.iot.presentation.schedule.components.skeleton


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.core.domain.model.iot.DummyIotRelays
import com.teknohole.designsystem.components.MyTeknoholeCard
import com.teknohole.designsystem.components.MyTeknoholeShimmerPlaceholder
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.rememberShimmerProgress
import com.teknohole.feature.iot.presentation.schedule.components.IotSelectableRelayItem

@Composable
fun IotSelectableRelayItemSkeleton(
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier,
) {
    MyTeknoholeCard(
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            MyTeknoholeShimmerPlaceholder(
                shimmerProgress,
                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.extraSmall,
                modifier = Modifier.size(22.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Column {
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.size(width = 75.dp, height = 14.dp)
                    )
                    Spacer(
                        Modifier.size(2.dp)
                    )
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.size(width = 180.dp, height = 22.dp)
                    )

                }
                MyTeknoholeShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.size(width = 75.dp, height = 12.dp)
                )
            }
            MyTeknoholeShimmerPlaceholder(
                shimmerProgress,
                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.size(width = 50.dp, height = 16.dp)
            )

        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IotSelectableRelayItemPreview() {
    MyTeknoholeTheme {
        val shimmerProgress = rememberShimmerProgress()
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IotSelectableRelayItemSkeleton(
                shimmerProgress = shimmerProgress
            )
            IotSelectableRelayItem(
                relay = DummyIotRelays[0],
                isSelected = false,
                onRelaySelected = { }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IotSelectableRelayItemDarkPreview() {
    MyTeknoholeTheme(
        darkTheme = true
    ) {
        val shimmerProgress = rememberShimmerProgress()
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IotSelectableRelayItemSkeleton(
                shimmerProgress = shimmerProgress
            )
            IotSelectableRelayItem(
                relay = DummyIotRelays[0],
                isSelected = false,
                onRelaySelected = { }
            )
        }
    }
}