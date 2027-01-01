package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaOutlinedButton
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialog
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogHeader
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsWarning
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme

@Composable
fun AiChatDeleteHistoriesDialog(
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
            title = "Hapus Histori Pesan?",
            subtitle = "Tindakan tidak dapat dibatalkan",
            icon = MaterialSymbolsWarning,
            iconTint = colorScheme.error,
            iconBackground = colorScheme.errorContainer.copy(alpha = 0.5f),
            subtitleColor = colorScheme.error,
            iconBorderColor = colorScheme.error.copy(alpha = 0.5f),
        )
        Text(
            "Seluruh pesan yang anda kirim maupun yang dikirim oleh AI Agent akan dihapus secara permanen.",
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
                    androidx.compose.material3.Icon(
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
            AiChatDeleteHistoriesDialog(
                visible = true,
                onDismissRequest = { },
                onConfirm = { },
                isDeleting = true
            )
        }
    }
}