package com.teknohole.serakarsa.feature.notification.presentation.notification.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaEmptyState
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaShimmerPlaceholder
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialog
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogActions
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogHeader
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsNotifications
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsWarning
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.core.designsystem.theme.cardTitle
import com.teknohole.serakarsa.core.designsystem.theme.iconColors
import com.teknohole.serakarsa.core.designsystem.utils.rememberShimmerProgress
import com.teknohole.serakarsa.feature.notification.R
import com.teknohole.serakarsa.feature.notification.presentation.notification.NotificationFilter
import com.teknohole.serakarsa.feature.notification.presentation.notification.labelRes

@Composable
fun NotificationPermissionBanner(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    SerakarsaCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        backgroundColor = MaterialTheme.colorScheme.iconColors(IconRole.Warning).background
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(
                imageVector = MaterialSymbolsWarning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.iconColors(IconRole.Warning).foreground
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.notification_permission_banner_title),
                    style = MaterialTheme.typography.cardTitle,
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
fun NotificationEmptyState(
    modifier: Modifier = Modifier,
    filter: NotificationFilter = NotificationFilter.ALL
) {
    val all = filter == NotificationFilter.ALL
    SerakarsaEmptyState(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        icon = MaterialSymbolsNotifications,
        title = if (all) stringResource(R.string.notification_empty_title)
            else stringResource(R.string.notification_category_empty, stringResource(filter.labelRes())),
        description = stringResource(
            if (all) R.string.notification_empty_subtitle else R.string.notification_filter_empty_hint
        )
    )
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
            SerakarsaCard(modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SerakarsaShimmerPlaceholder(
                        progress = progress,
                        modifier = Modifier.size(40.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SerakarsaShimmerPlaceholder(
                            progress = progress,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(14.dp)
                        )
                        SerakarsaShimmerPlaceholder(
                            progress = progress,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                        )
                        SerakarsaShimmerPlaceholder(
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
    SerakarsaDialog(
        visible = true,
        onDismissRequest = onDismiss
    ) {
        SerakarsaDialogHeader(
            iconRole = IconRole.Danger,
            title = stringResource(R.string.notification_delete_all_title),
            subtitle = stringResource(R.string.notification_delete_all_message),
            icon = MaterialSymbolsWarning
        )
        SerakarsaDialogActions {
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
