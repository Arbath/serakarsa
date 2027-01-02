package com.teknohole.serakarsa.feature.account.presentation.account.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialog
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogActions
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogHeader
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.feature.account.R

@Composable
fun AccountDeviceDeleteDialog(
    deviceName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    SerakarsaDialog(
        visible = true,
        onDismissRequest = onDismiss
    ) {
        SerakarsaDialogHeader(
            iconRole = IconRole.Danger,
            title = stringResource(R.string.account_device_delete_dialog_title),
            subtitle = stringResource(
                R.string.account_device_delete_dialog_message,
                deviceName
            ),
            icon = MaterialSymbolsDelete,
        )
        SerakarsaDialogActions {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.account_delete_dialog_cancel))
            }
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.account_device_delete_confirm),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}