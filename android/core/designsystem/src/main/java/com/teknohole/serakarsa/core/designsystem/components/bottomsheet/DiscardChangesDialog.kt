package com.teknohole.serakarsa.core.designsystem.components.bottomsheet

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
internal fun DiscardChangesDialog(onDiscard: () -> Unit, onContinue: () -> Unit) {
    AlertDialog(
        onDismissRequest = onContinue,
        title = { Text("Buang perubahan?") },
        text = { Text("Perubahan yang belum disimpan akan hilang.") },
        confirmButton = {
            TextButton(onClick = onDiscard) {
                Text("Buang perubahan", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onContinue) { Text("Lanjutkan mengedit") } }
    )
}
