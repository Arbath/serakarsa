package com.teknohole.serakarsa.feature.account.presentation.account.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaFilledButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaOutlinedButton
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialog
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogHeader
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.feature.account.R

@Composable
fun AccountDeleteAccountDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit
) {
    val danger = MaterialTheme.colorScheme.error
    val dangerContainer = MaterialTheme.colorScheme.errorContainer

    SerakarsaDialog(
        visible = visible,
        onDismissRequest = onDismissRequest
    ) {
        SerakarsaDialogHeader(
            title = stringResource(R.string.account_delete_dialog_title),
            icon = MaterialSymbolsDelete,
            iconTint = danger,
            iconBackground = dangerContainer,
            iconBorderColor = danger.copy(alpha = 0.10f)
        )
        Text(
            text = stringResource(R.string.account_delete_dialog_message),
            modifier = Modifier.padding(horizontal = 22.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            SerakarsaOutlinedButton(
                onClick = onDismissRequest,
                text = stringResource(R.string.account_delete_dialog_cancel),
                textStyle = MaterialTheme.typography.titleSmall,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                ),
                horizontalPadding = 18.dp,
                verticalPadding = 8.dp
            )
            Spacer(Modifier.width(8.dp))
            SerakarsaFilledButton(
                onClick = onConfirm,
                text = stringResource(R.string.account_delete_dialog_confirm),
                filledWidth = false,
                textStyle = MaterialTheme.typography.titleSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = danger,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                horizontalPadding = 18.dp,
                verticalPadding = 8.dp
            )
        }
    }
}
