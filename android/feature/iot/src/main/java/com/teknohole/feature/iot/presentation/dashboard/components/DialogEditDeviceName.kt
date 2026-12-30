package com.teknohole.feature.iot.presentation.dashboard.components


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.teknohole.core.common.state.FormField
import com.teknohole.designsystem.components.MyTeknoholeFilledButton
import com.teknohole.designsystem.components.MyTeknoholeOutlinedButton
import com.teknohole.designsystem.components.MyTeknoholeTextField
import com.teknohole.designsystem.components.dialog.MyTeknoholeDialog
import com.teknohole.designsystem.components.dialog.MyteknoholeDialogHeader
import com.teknohole.designsystem.icons.MaterialSymbolsEdit
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.asString

@Composable
fun DialogEditDeviceName(
    visible: Boolean,
    isUpdating: Boolean,
    formField: FormField<String>,
    onValueChange: (String) -> Unit,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme


    MyTeknoholeDialog(
        visible, onDismissRequest, modifier,
        properties = DialogProperties(
            dismissOnBackPress = !isUpdating,
            dismissOnClickOutside = !isUpdating
        )
    ) {
        MyteknoholeDialogHeader(
            title = "Edit Nama Perangkat",
            subtitle = "Ubah nama perangkat anda",
            icon = MaterialSymbolsEdit,
            iconTint = colorScheme.primary,
            iconBackground = colorScheme.surfaceVariant,
            subtitleColor = colorScheme.onSurfaceVariant,
            iconBorderColor = colorScheme.primary.copy(alpha = 0.5f),
        )
        MyTeknoholeTextField(
            value = formField.value,
            onValueChange = onValueChange,
            isError = formField.isError,
            errorMessage = formField.error?.asString(),
            label = "Nama Perangkat",
            placeholder = "Masukkan nama perangkat",
            modifier = Modifier.padding(horizontal = 22.dp)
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
                enabled = !isUpdating
            )
            Spacer(Modifier.width(12.dp))
            MyTeknoholeFilledButton(
                onClick = onConfirm,
                text = "Simpan",
                isLoading = isUpdating,
                enabled = !isUpdating,
                filledWidth = false
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiChatDeleteHistoriesDialogPreview() {
    MyTeknoholeTheme {
        Box(Modifier.padding(10.dp)) {
            DialogEditDeviceName(
                visible = true,
                onDismissRequest = { },
                onConfirm = { },
                isUpdating = false,
                onValueChange = {},
                formField = FormField(
                    "testing",
//                    error = UiText.DynamicString("testing")
                )
            )
        }
    }
}