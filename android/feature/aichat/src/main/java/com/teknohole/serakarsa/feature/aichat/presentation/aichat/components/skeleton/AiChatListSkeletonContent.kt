package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components.skeleton


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress

@Composable
fun AiChatListSkeletonContent(
    modifier: Modifier = Modifier,
    maxBubbleWidth: Dp,
) {

    val shimmerProgress = rememberShimmerProgress(durationMillis = 1200)

    LazyColumn(
        modifier = modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        items(
            count = 8,
            key = { index -> "chat-skeleton-$index" }
        ) { index ->
            if (index % 2 == 0) {
                UserChatBubbleSkeletonItem(
                    maxBubbleWidth, shimmerProgress
                )
            } else {
                AiBotChatBubbleSkeletonItem(
                    maxBubbleWidth, shimmerProgress
                )
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun AiChatListSkeletonContentPreview() {
    SerakarsaTheme {
        AiChatListSkeletonContent(
            maxBubbleWidth = 200.dp,
            modifier = Modifier.fillMaxSize()
        )
    }
}