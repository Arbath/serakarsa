package com.teknohole.feature.notification.presentation.notification.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.components.MyTeknoholeCard
import com.teknohole.designsystem.components.MyTeknoholeShimmerPlaceholder
import com.teknohole.designsystem.components.dialog.MyTeknoholeDialog
import com.teknohole.designsystem.components.dialog.MyteknoholeDialogHeader
import com.teknohole.designsystem.icons.MaterialSymbolsNotifications
import com.teknohole.designsystem.icons.MaterialSymbolsWarning
import com.teknohole.designsystem.utils.rememberShimmerProgress
import com.teknohole.feature.notification.R

@Composable
fun NotificationPermissionBanner(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    MyTeknoholeCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        backgroundColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.15f)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(
                imageVector = MaterialSymbolsWarning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.notification_permission_banner_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.notification_permission_banner_message),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
                TextButton(
                    onClick = onOpenSettings,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(stringResource(R.string.notification_permission_banner_action))
                }
            }
        }
    }
}

@Composable
fun NotificationEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = MaterialSymbolsNotifications,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = stringResource(R.string.notification_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = stringResource(R.string.notification_empty_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
fun NotificationSkeleton(modifier: Modifier = Modifier) {
    val progress = rememberShimmerProgress()
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(List(6) { it }) {
            MyTeknoholeCard(modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MyTeknoholeShimmerPlaceholder(
                        progress = progress,
                        modifier = Modifier.size(40.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MyTeknoholeShimmerPlaceholder(
                            progress = progress,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(14.dp)
                        )
                        MyTeknoholeShimmerPlaceholder(
                            progress = progress,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                        )
                        MyTeknoholeShimmerPlaceholder(
                            progress = progress,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.3f)
                                .height(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationDeleteAllDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    MyTeknoholeDialog(
        visible = true,
        onDismissRequest = onDismiss
    ) {
        MyteknoholeDialogHeader(
            title = stringResource(R.string.notification_delete_all_title),
            subtitle = stringResource(R.string.notification_delete_all_message),
            icon = MaterialSymbolsWarning
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.notification_cancel))
            }
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.notification_delete_all_confirm),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}