package com.teknohole.serakarsa.core.designsystem.components.iot

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaShimmerPlaceholder
import com.teknohole.serakarsa.core.designsystem.icons.sensors
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress

@Composable
fun IotDeviceSensorDHT22ItemSkeleton(
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                shape = MaterialTheme.shapes.medium
            )
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                sensors,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.size(6.dp))

            SerakarsaShimmerPlaceholder(
                shimmerProgress,
                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .width(90.dp)
                    .height(18.dp)
            )
            Spacer(Modifier.weight(1f))
            SerakarsaShimmerPlaceholder(
                shimmerProgress,
                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.extraSmall,
                modifier = Modifier
                    .width(45.dp)
                    .height(20.dp)
            )

        }
        Spacer(Modifier.size(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {


            SerakarsaShimmerPlaceholder(
                shimmerProgress,
                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .width(150.dp)
                    .height(50.dp)
            )
            SerakarsaShimmerPlaceholder(
                shimmerProgress,
                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .width(150.dp)
                    .height(50.dp)
            )

        }
        Spacer(Modifier.size(12.dp))
        SerakarsaShimmerPlaceholder(
            shimmerProgress,
            baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .width(90.dp)
                .height(12.dp)
                .align(Alignment.End)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IotDeviceSensorDHT22ItemSkeletonPreview() {
    val shimmerProgress = rememberShimmerProgress()
    SerakarsaTheme {
        Box(Modifier.padding(10.dp)) {
            IotDeviceSensorDHT22ItemSkeleton(
                shimmerProgress
            )
        }
    }
}