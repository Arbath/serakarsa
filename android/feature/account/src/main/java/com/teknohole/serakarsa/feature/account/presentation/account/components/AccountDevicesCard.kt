package com.teknohole.serakarsa.feature.account.presentation.account.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaAsyncContent
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaChip
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaEmptyState
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaFieldSkeleton
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsManageAccounts
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsNotifications
import com.teknohole.serakarsa.core.domain.repository.UserDevice
import com.teknohole.serakarsa.feature.account.R

@Composable
fun AccountDevicesCard(
    devices: List<UserDevice>,
    isLoading: Boolean,
    errorMessage: String?,
    currentDeviceId: String?,
    deletingDeviceId: String?,
    onDeleteClick: (UserDevice) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SerakarsaCard(
        modifier = modifier,
        padding = PaddingValues(0.dp),
        shape = MaterialTheme.shapes.large
    ) {
        SerakarsaAsyncContent(
            isLoading = isLoading && devices.isEmpty(),
            isError = errorMessage != null && devices.isEmpty(),
            loading = { SerakarsaFieldSkeleton(modifier = Modifier.padding(16.dp)) }
        ) {
            when {
                errorMessage != null && devices.isEmpty() -> ErrorRow(
                    message = errorMessage,
                    onRetryClick = onRetryClick
                )

                devices.isEmpty() -> EmptyRow()

                else -> Column {
                    devices.forEachIndexed { index, device ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                            )
                        }
                        DeviceRow(
                            device = device,
                            isCurrent = device.id == currentDeviceId,
                            isDeleting = device.id == deletingDeviceId,
                            onDeleteClick = { onDeleteClick(device) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceRow(
    device: UserDevice,
    isCurrent: Boolean,
    isDeleting: Boolean,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = MaterialSymbolsNotifications,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = device.name.ifBlank { device.platform },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isCurrent) {
                    SerakarsaChip(
                        text = stringResource(R.string.account_device_current_badge),
                        surfaceColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                        onSurfaceColor = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = stringResource(R.string.account_device_platform, device.platform),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.account_device_token, device.maskedToken()),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isDeleting) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = MaterialSymbolsDelete,
                    contentDescription = stringResource(R.string.account_device_delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun EmptyRow() {
    SerakarsaEmptyState(
        icon = MaterialSymbolsManageAccounts,
        title = stringResource(R.string.account_devices_empty),
        description = stringResource(R.string.account_devices_empty_hint),
        modifier = Modifier.padding(horizontal = 16.dp),
        compact = true
    )
}

@Composable
private fun ErrorRow(message: String, onRetryClick: () -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = onRetryClick) {
            Text(stringResource(R.string.account_devices_retry))
        }
    }
}

/** Token tidak pernah ditampilkan utuh. */
private fun UserDevice.maskedToken(): String =
    if (fcmToken.length <= 8) fcmToken else "${fcmToken.take(4)}â€¦${fcmToken.takeLast(4)}"
