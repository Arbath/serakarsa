package com.teknohole.feature.iot.presentation.device.components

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
import com.teknohole.designsystem.components.MyTeknoholeFilledButton
import com.teknohole.designsystem.components.MyTeknoholeOutlinedButton
import com.teknohole.designsystem.components.dialog.MyTeknoholeDialog
import com.teknohole.designsystem.components.dialog.MyteknoholeDialogHeader
import com.teknohole.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.designsystem.icons.MaterialSymbolsWarning
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.feature.iot.R

@Composable
fun DialogDeleteDevice(
    visible: Boolean,
    isDeleting: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    MyTeknoholeDialog(
        visible, onDismissRequest, modifier,
        properties = DialogProperties(
            dismissOnBackPress = !isDeleting,
            dismissOnClickOutside = !isDeleting
        )
    ) {
        MyteknoholeDialogHeader(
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
            MyTeknoholeOutlinedButton(
                onClick = onDismissRequest,
                text = "Batal",
                border = BorderStroke(
                    width = 1.dp,
                    color = colorScheme.outline.copy(alpha = 0.2f)
                ),
                enabled = !isDeleting
            )
            Spacer(Modifier.width(12.dp))
            MyTeknoholeFilledButton(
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
    MyTeknoholeTheme {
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