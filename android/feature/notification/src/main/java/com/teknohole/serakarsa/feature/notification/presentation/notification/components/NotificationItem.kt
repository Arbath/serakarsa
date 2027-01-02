package com.teknohole.serakarsa.feature.notification.presentation.notification.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBoxIcon
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.core.domain.model.notification.AppNotification
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import com.teknohole.serakarsa.feature.notification.R
import com.teknohole.serakarsa.feature.notification.presentation.notification.NotificationItemUiModel
import com.teknohole.serakarsa.feature.notification.presentation.notification.contentDescriptionRes
import com.teknohole.serakarsa.feature.notification.presentation.notification.icon
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationItem(
    item: NotificationItemUiModel,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dismissState = key(item.swipeAttempt) { rememberSwipeToDismissBoxState() }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        onDismiss = { direction ->
            if (direction == SwipeToDismissBoxValue.EndToStart) onDelete()
        },
        backgroundContent = {
            SwipeDeleteBackground(offset = dismissState::requireOffset)
        }
    ) {
        val notification = item.notification
        SerakarsaCard(
            onClick = onOpen,
            padding = PaddingValues(0.dp),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimensions.contentPadding),
                horizontalArrangement = Arrangement.spacedBy(Dimensions.cardGap)
            ) {
                SerakarsaBoxIcon(
                    iconImageVector = notification.category.icon(),
                    contentDescription = stringResource(notification.category.contentDescriptionRes()),
                    role = IconRole.Neutral
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = notification.title.ifBlank {
                                stringResource(R.string.notification_title)
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (notification.isRead) FontWeight.Medium else FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (!notification.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }

                    if (notification.body.isNotBlank()) {
                        Text(
                            text = notification.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Text(
                        text = item.timeLabel.asString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationItemPreview() {
    SerakarsaTheme {
        Box(Modifier.padding(10.dp)) {
            NotificationItem(
                item = NotificationItemUiModel(
                    notification = AppNotification(
                        id = "1",
                        title = "testing",
                        body = "testing123",
                        category = NotificationCategory.SYSTEM,
                        receivedAt = Date(),
                        isRead = false
                    ), timeLabel = UiText.DynamicString("10.00")
                ),
                onOpen = {},
                onDelete = {}
            )
        }
    }
}