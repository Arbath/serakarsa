package com.teknohole.serakarsa.feature.account.presentation.account.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaFilledButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaOutlinedButton
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialog
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogActions
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogHeader
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.feature.account.R

@Composable
fun AccountDeleteAccountDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit
) {
    val danger = MaterialTheme.colorScheme.error

    SerakarsaDialog(
        visible = visible,
        onDismissRequest = onDismissRequest
    ) {
        SerakarsaDialogHeader(
            iconRole = IconRole.Danger,
            title = stringResource(R.string.account_delete_dialog_title),
            icon = MaterialSymbolsDelete,
        )
        Text(
            text = stringResource(R.string.account_delete_dialog_message),
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SerakarsaDialogActions {
            SerakarsaOutlinedButton(
                onClick = onDismissRequest,
                text = stringResource(R.string.account_delete_dialog_cancel),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            )
            SerakarsaFilledButton(
                onClick = onConfirm,
                text = stringResource(R.string.account_delete_dialog_confirm),
                filledWidth = false,
                colors = ButtonDefaults.buttonColors(
                    containerColor = danger,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            )
        }
    }
}
