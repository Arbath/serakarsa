package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components

import com.teknohole.serakarsa.feature.aichat.presentation.aichat.ApprovalCard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.common.utils.toDateHeaderFormat
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaAsyncContent
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.ChatBubbleUiItem
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.components.skeleton.AiChatListSkeletonContent
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

@Composable
fun AiChatListContent(
    modifier: Modifier = Modifier,
    isHistoryLoaded: Boolean,
    chatMessages: List<ChatBubbleUiItem>,
    approvals: List<ApprovalCard> = emptyList(),
    onDecision: (String, Boolean) -> Unit = { _, _ -> },
) {
    val listState = rememberLazyListState()

    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val maxBubbleWidth = remember(windowInfo.containerSize, density) {
        with(density) {
            (windowInfo.containerSize.width * 0.70f).toDp()
        }
    }

    val groupedChats = remember(chatMessages) {
        chatMessages.groupBy { chat ->
            chat.message.timestamp.toDateHeaderFormat()
        }
    }

    val targetLastIndex = remember(groupedChats) {
        val totalHeaders = groupedChats.keys.size
        val totalMessages = chatMessages.size
        (totalHeaders + totalMessages - 1).coerceAtLeast(0)
    }


    val lastMessageId = chatMessages.lastOrNull()?.uiId

    LaunchedEffect(
        isHistoryLoaded,
        chatMessages.size,
        targetLastIndex,
        lastMessageId
    ) {
        if (!isHistoryLoaded || chatMessages.isEmpty()) return@LaunchedEffect

        listState.scrollToItemBottom(targetLastIndex)
    }

    LaunchedEffect(
        listState,
        targetLastIndex,
        isHistoryLoaded
    ) {
        if (!isHistoryLoaded || chatMessages.isEmpty()) return@LaunchedEffect

        var previousSize: Int? = null
        var wasAtBottom = false

        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastItem = layoutInfo.visibleItemsInfo.firstOrNull { it.index == targetLastIndex }

            Pair(lastItem?.size, !listState.canScrollForward)
        }
            .collect { (currentItemSize, currentlyAtBottom) ->

                if (currentItemSize != null) {
                    val oldSize = previousSize

                    if (oldSize != null && currentItemSize > oldSize && wasAtBottom) {
                        val heightDifference = (currentItemSize - oldSize).toFloat()

                        listState.scroll {
                            scrollBy(heightDifference)
                        }
                    }
                    previousSize = currentItemSize

                }

                wasAtBottom = currentlyAtBottom
            }
    }

    SerakarsaAsyncContent(
        isLoading = !isHistoryLoaded && chatMessages.isEmpty(),
        modifier = modifier,
        loading = {
            AiChatListSkeletonContent(maxBubbleWidth = maxBubbleWidth, modifier = Modifier.fillMaxSize())
        }
    ) {
        if (chatMessages.isEmpty()) {
            AiChatEmptyState(modifier = Modifier.fillMaxSize())
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("ai_chat_lazy_column"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                groupedChats.forEach { (dateHeader, chatsInDate) ->
                    stickyHeader(key = "date:$dateHeader") {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            SerakarsaChip(
                                text = dateHeader,
                                surfaceColor = MaterialTheme.colorScheme.surfaceContainer,
                            )
                        }
                    }

                    items(items = chatsInDate, key = { it.uiId }) { uiItem ->
                        if (uiItem.message.isUser) {
                            UserChatBubbleItem(
                                maxBubbleWidth = maxBubbleWidth,
                                chatMessage = uiItem.message
                            )
                        } else {
                            AiBotChatBubbleItem(
                                approvals = approvals.filter { it.action.messageId == uiItem.message.id },
                                onDecision = onDecision,
                                maxBubbleWidth = maxBubbleWidth * 1.18f,
                                chatMessage = uiItem.message,
                                isTyping = uiItem.isTyping,
                                toolActivities = uiItem.toolActivities,
                                markdownState = uiItem.markdownState
                            )
                        }
                    }

                }

            }
        }
    }
}

private suspend fun LazyListState.scrollToItemBottom(
    index: Int
) {
    if (index < 0) return

    snapshotFlow {
        layoutInfo.totalItemsCount
    }.first { totalItems ->
        totalItems > index
    }

    scrollToItem(index)

    val itemSize = snapshotFlow {
        layoutInfo.visibleItemsInfo
            .firstOrNull { it.index == index }
            ?.size
    }.filterNotNull().first()

    val viewportHeight = (
            layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
            ).coerceAtLeast(0)

    val scrollOffset = (itemSize - viewportHeight).coerceAtLeast(0)

    scrollToItem(
        index = index,
        scrollOffset = scrollOffset
    )

}