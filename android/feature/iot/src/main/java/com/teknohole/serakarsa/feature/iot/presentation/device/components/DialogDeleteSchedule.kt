package com.teknohole.serakarsa.feature.iot.presentation.device.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaOutlinedButton
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialog
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogActions
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogHeader
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsWarning
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme

@Composable
fun DialogDeleteSchedule(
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
            iconRole = IconRole.Danger,
            title = "Hapus Jadwal?",
            subtitle = "Tindakan tidak dapat dibatalkan",
            icon = MaterialSymbolsWarning,
            subtitleColor = colorScheme.error,
        )
        Text(
            "Jadwal yang anda pilih akan dihapus secara permanen, apakah anda yakin?",
            modifier = Modifier.padding(
                vertical = 8.dp,
                horizontal = 16.dp
            )
        )
        Spacer(Modifier.height(12.dp))

        HorizontalDivider(
            color = colorScheme.outlineVariant.copy(alpha = 0.5f),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        SerakarsaDialogActions {
            SerakarsaOutlinedButton(
                onClick = onDismissRequest,
                text = "Batal",
                border = BorderStroke(
                    width = 1.dp,
                    color = colorScheme.outline.copy(alpha = 0.2f)
                ),
                enabled = !isDeleting
            )
            Button(
                onClick = onConfirm,
                enabled = !isDeleting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.error,
                    contentColor = colorScheme.onError
                )
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = colorScheme.onError,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = MaterialSymbolsDelete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(Modifier.size(8.dp))

                Text(
                    text = if (isDeleting) {
                        "Menghapus..."
                    } else {
                        "Hapus"
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiChatDeleteHistoriesDialogPreview() {
    SerakarsaTheme {
        Box(Modifier.padding(10.dp)) {
            DialogDeleteSchedule(
                visible = true,
                onDismissRequest = { },
                onConfirm = { },
                isDeleting = false
            )
        }
    }
}