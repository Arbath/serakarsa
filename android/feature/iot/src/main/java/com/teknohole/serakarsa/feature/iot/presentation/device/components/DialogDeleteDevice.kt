package com.teknohole.serakarsa.feature.iot.presentation.device.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaFilledButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaOutlinedButton
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialog
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogHeader
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsWarning
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.feature.iot.R

@Composable
fun DialogDeleteDevice(
    visible: Boolean,
    isDeleting: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    SerakarsaDialog(
        visible, onDismissRequest, modifier,
        properties = DialogProperties(
            dismissOnBackPress = !isDeleting,
            dismissOnClickOutside = !isDeleting
        )
    ) {
        SerakarsaDialogHeader(
            title = stringResource(R.string.iot_dialog_device_delete_title),
            subtitle = stringResource(R.string.iot_dialog_device_delete_subtitle),
            icon = MaterialSymbolsWarning,
            iconTint = colorScheme.error,
            iconBackground = colorScheme.errorContainer.copy(alpha = 0.5f),
            subtitleColor = colorScheme.error,
            iconBorderColor = colorScheme.error.copy(alpha = 0.5f),
        )
        Text(
            stringResource(R.string.iot_dialog_device_delete_content),
            modifier = Modifier.padding(
                vertical = 8.dp,
                horizontal = 22.dp
            )
        )
        Spacer(Modifier.height(12.dp))

        HorizontalDivider(
            color = colorScheme.outlineVariant.copy(alpha = 0.5f),
            modifier = Modifier.padding(horizontal = 22.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SerakarsaOutlinedButton(
                onClick = onDismissRequest,
                text = "Batal",
                border = BorderStroke(
                    width = 1.dp,
                    color = colorScheme.outline.copy(alpha = 0.2f)
                ),
                enabled = !isDeleting
            )
            Spacer(Modifier.width(12.dp))
            SerakarsaFilledButton(
                onClick = onConfirm,
                text = "Hapus",
                enabled = !isDeleting,
                isLoading = isDeleting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.error,
                    contentColor = colorScheme.onError
                ),
                prefixIcon = MaterialSymbolsDelete,
                filledWidth = false
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiChatDeleteDeviceDialogPreview() {
    SerakarsaTheme {
        Box(Modifier.padding(10.dp)) {
            DialogDeleteDevice(
                visible = true,
                onDismissRequest = { },
                onConfirm = { },
                isDeleting = false
            )
        }
    }
}