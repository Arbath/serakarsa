package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components

import com.teknohole.serakarsa.feature.aichat.presentation.aichat.ApprovalCard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mikepenz.markdown.model.State as MarkdownParseState
import com.teknohole.serakarsa.core.common.utils.toChatTimeFormat
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBoxIcon
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaPhotoProfile
import com.teknohole.serakarsa.core.designsystem.icons.LucideBotMessageSquare
import com.teknohole.serakarsa.core.designsystem.utils.serakarsaCardShadow
import com.teknohole.serakarsa.feature.aichat.domain.model.ChatMessage
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.AiToolActivity
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.AiToolStatus

@Composable
fun UserChatBubbleItem(
    maxBubbleWidth: Dp,
    chatMessage: ChatMessage,
    modifier: Modifier = Modifier
) {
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
            Box(
                modifier = Modifier
                    .serakarsaCardShadow()
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 0.dp,
                            bottomStart = 16.dp,
                            bottomEnd = 16.dp
                        )
                    )
                    .padding(14.dp)
            ) {
                Text(
                    chatMessage.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Text(
                chatMessage.timestamp.toChatTimeFormat(),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.padding(4.dp)
            )
        }
        Spacer(Modifier.size(10.dp))
        SerakarsaPhotoProfile(
            imageUrl = null,
            withShadow = false,
            modifier = Modifier.size(40.dp)
        )
    }
}

@Composable
fun AiBotChatBubbleItem(
    maxBubbleWidth: Dp,
    chatMessage: ChatMessage,
    isTyping: Boolean,
    toolActivities: List<AiToolActivity>,
    approvals: List<ApprovalCard>,
    onDecision: (String, Boolean) -> Unit,
    markdownState: MarkdownParseState?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.Start
    ) {
        SerakarsaBoxIcon(
            iconImageVector = LucideBotMessageSquare,
            contentDescription = "Logo AI",
            shape = CircleShape
        )
        Spacer(Modifier.size(10.dp))
        Column(
            modifier = Modifier.widthIn(max = maxBubbleWidth),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (toolActivities.isNotEmpty()) AiToolActivityList(toolActivities)
            if (isTyping || chatMessage.text.isNotBlank() || markdownState != null) Column(
                modifier = Modifier
                    .serakarsaCardShadow()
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
                when {
                    isTyping && chatMessage.text.isNotBlank() -> {
                        AiChatMarkdownStreamingContent(
                            text = chatMessage.text
                        )
                    }

                    markdownState != null -> AiChatMarkdownContent(
                        markdownState = markdownState
                    )


                    chatMessage.text.isNotBlank() -> {
                        Text(
                            chatMessage.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (isTyping && (chatMessage.text.isBlank() ||
                        toolActivities.any { it.status == AiToolStatus.Running })
                ) {
                    TypingDotsIndicator()
                }
            }
            approvals.forEach { item ->
                androidx.compose.runtime.key(item.action.id) { AiApprovalCard(item, onDecision) }
            }
            Text(
                chatMessage.timestamp.toChatTimeFormat(),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.padding(4.dp)
            )
        }
    }
}
