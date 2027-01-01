package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress

@Composable
fun SerakarsaSkeletonList(
    modifier: Modifier = Modifier,
    count: Int = 3,
    spacing: Dp = 12.dp,
    item: @Composable () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        repeat(count) { item() }
    }
}

@Composable
fun SerakarsaFieldSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 1
) {
    val progress = rememberShimmerProgress()
    SerakarsaSkeletonList(modifier = modifier, count = count) {
        SerakarsaShimmerPlaceholder(
            progress = progress,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = MaterialTheme.shapes.medium
        )
    }
}
