package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaFilledButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaOutlinedButton
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialog
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogActions
import com.teknohole.serakarsa.core.designsystem.components.dialog.SerakarsaDialogHeader
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsDelete
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsWarning
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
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
            iconRole = IconRole.Danger,
            title = "Hapus Histori Pesan?",
            subtitle = "Tindakan tidak dapat dibatalkan",
            icon = MaterialSymbolsWarning,
            subtitleColor = colorScheme.error,
        )
        Text(
            "Semua pesan dengan Sera dan permintaan persetujuan yang masih tertunda akan dihapus.",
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
            SerakarsaFilledButton(
                onClick = onConfirm,
                text = "Hapus",
                prefixIcon = MaterialSymbolsDelete,
                filledWidth = false,
                isLoading = isDeleting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.error,
                    contentColor = colorScheme.onError
                )
            )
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