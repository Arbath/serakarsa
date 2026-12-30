package com.teknohole.feature.aichat.presentation.aichat.components.skeleton


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.components.MyTeknoholeBoxIcon
import com.teknohole.designsystem.components.MyTeknoholeShimmerPlaceholder
import com.teknohole.designsystem.icons.LucideBotMessageSquare
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.myTeknoholeCardShadow
import com.teknohole.designsystem.utils.rememberShimmerProgress

@Composable
fun UserChatBubbleSkeletonItem(
    maxBubbleWidth: Dp,
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier
) {
    val baseColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f)
    val highlightColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.End
    ) {

        Column(
            modifier = Modifier.widthIn(max = maxBubbleWidth),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.End
        ) {
            Column(
                modifier = Modifier
                    .myTeknoholeCardShadow()
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 0.dp,
                            bottomStart = 16.dp,
                            bottomEnd = 16.dp
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MyTeknoholeShimmerPlaceholder(
                    progress = shimmerProgress,

                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .height(10.dp),
                    baseColor, highlightColor
                )
                MyTeknoholeShimmerPlaceholder(
                    progress = shimmerProgress,
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(10.dp),
                    baseColor, highlightColor
                )
            }
            MyTeknoholeShimmerPlaceholder(
                progress = shimmerProgress,
                modifier = Modifier
                    .padding(4.dp)
                    .fillMaxWidth(0.20f)
                    .height(7.dp),
            )

        }
        Spacer(Modifier.size(10.dp))
        MyTeknoholeShimmerPlaceholder(
            shimmerProgress,
            modifier = Modifier.size(40.dp),

            )
    }
}

@Composable
fun AiBotChatBubbleSkeletonItem(
    maxBubbleWidth: Dp,
    shimmerProgress: State<Float>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.Start
    ) {
        MyTeknoholeBoxIcon(
            iconImageVector = LucideBotMessageSquare,
            contentDescription = "Logo AI",
            iconSize = 20,
            boxInnerPadding = 20,
            iconColor = Color.White,
            backgroundColor = MaterialTheme.colorScheme.primary,
            shape = CircleShape
        )
        Spacer(Modifier.size(10.dp))
        Column(
            modifier = Modifier.widthIn(max = maxBubbleWidth),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Column(
                modifier = Modifier
                    .myTeknoholeCardShadow()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 16.dp,
                            bottomStart = 16.dp,
                            bottomEnd = 16.dp
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {

                MyTeknoholeShimmerPlaceholder(
                    progress = shimmerProgress,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .height(10.dp)
                )
                MyTeknoholeShimmerPlaceholder(
                    progress = shimmerProgress,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .height(10.dp)
                )
                MyTeknoholeShimmerPlaceholder(
                    progress = shimmerProgress,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .height(10.dp)
                )

            }
            MyTeknoholeShimmerPlaceholder(
                progress = shimmerProgress,
                modifier = Modifier
                    .padding(4.dp)
                    .fillMaxWidth(0.20f)
                    .height(7.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiChatBubbleSkeletonPreviewItem() {
    MyTeknoholeTheme {
        val shimmerProgress = rememberShimmerProgress()
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UserChatBubbleSkeletonItem(
                maxBubbleWidth = 200.dp,
                shimmerProgress = shimmerProgress,
            )
            AiBotChatBubbleSkeletonItem(
                maxBubbleWidth = 200.dp,
                shimmerProgress = shimmerProgress
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiChatBubbleSkeletonPreviewItemDark() {
    MyTeknoholeTheme(darkTheme = true) {
        val shimmerProgress = rememberShimmerProgress()
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UserChatBubbleSkeletonItem(
                maxBubbleWidth = 200.dp,
                shimmerProgress = shimmerProgress,
            )
            AiBotChatBubbleSkeletonItem(
                maxBubbleWidth = 200.dp,
                shimmerProgress = shimmerProgress
            )
        }
    }
}