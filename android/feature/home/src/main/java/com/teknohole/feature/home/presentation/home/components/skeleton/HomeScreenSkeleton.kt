package com.teknohole.feature.home.presentation.home.components.skeleton

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.components.MyTeknoholeCard
import com.teknohole.designsystem.components.MyTeknoholeShimmerPlaceholder
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.rememberShimmerProgress


@Composable
fun HomeScreenProfileWelcomeSkeleton(
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier,
) {
    MyTeknoholeCard(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MyTeknoholeShimmerPlaceholder(
                shimmerProgress,
                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(48.dp),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MyTeknoholeShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(20.dp)
                )
                MyTeknoholeShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(14.dp)
                )
            }
        }
    }
}

@Composable
fun HomeScreenCreditComponentSkeleton(
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier
) {
    MyTeknoholeCard(modifier = modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.size(24.dp),
                        shape = RoundedCornerShape(6.dp)
                    )
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .width(60.dp)
                            .height(16.dp)
                    )
                }
                MyTeknoholeShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .width(90.dp)
                        .height(16.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .width(80.dp)
                            .height(12.dp)
                    )
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .width(130.dp)
                            .height(24.dp)
                    )
                }
                MyTeknoholeShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .width(100.dp)
                        .height(40.dp),
                    shape = RoundedCornerShape(50.dp)
                )
            }
        }
    }
}

@Composable
fun HomeScreenServicesSkeleton(
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MyTeknoholeShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .width(140.dp)
                        .height(20.dp)
                )
                MyTeknoholeShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .width(180.dp)
                        .height(12.dp)
                )
            }
            MyTeknoholeShimmerPlaceholder(
                shimmerProgress,
                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .width(60.dp)
                    .height(16.dp)
            )
        }

        FlowRow(
            maxItemsInEachRow = 2,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(3) {
                MyTeknoholeCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MyTeknoholeShimmerPlaceholder(
                                shimmerProgress,
                                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.size(40.dp),
                                shape = RoundedCornerShape(8.dp)
                            )
                            MyTeknoholeShimmerPlaceholder(
                                shimmerProgress,
                                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .width(50.dp)
                                    .height(20.dp),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                        MyTeknoholeShimmerPlaceholder(
                            shimmerProgress,
                            baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(18.dp)
                        )
                        MyTeknoholeShimmerPlaceholder(
                            shimmerProgress,
                            baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(12.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
fun HomeScreenIoTItemSkeleton(
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier
) {
    MyTeknoholeCard(modifier = modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MyTeknoholeShimmerPlaceholder(
                            shimmerProgress,
                            baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .width(70.dp)
                                .height(14.dp)
                        )
                        MyTeknoholeShimmerPlaceholder(
                            shimmerProgress,
                            baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .width(60.dp)
                                .height(16.dp),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .width(160.dp)
                            .height(20.dp)
                    )
                    MyTeknoholeShimmerPlaceholder(
                        shimmerProgress,
                        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .width(200.dp)
                            .height(14.dp)
                    )
                }
                MyTeknoholeShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MyTeknoholeShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp),
                    shape = MaterialTheme.shapes.extraSmall
                )
                MyTeknoholeShimmerPlaceholder(
                    shimmerProgress,
                    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp),
                    shape = MaterialTheme.shapes.extraSmall
                )
            }

            MyTeknoholeShimmerPlaceholder(
                shimmerProgress,
                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp)
            )
        }
    }
}

@Composable
fun HomeScreenSkeleton(
    modifier: Modifier = Modifier
) {
    val shimmerProgress = rememberShimmerProgress()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 24.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        HomeScreenProfileWelcomeSkeleton(shimmerProgress)
        HomeScreenCreditComponentSkeleton(shimmerProgress)
        HomeScreenServicesSkeleton(shimmerProgress)
        HomeScreenIoTItemSkeleton(shimmerProgress)
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenSkeletonPreview() {
    MyTeknoholeTheme {
        HomeScreenSkeleton()
    }
}
