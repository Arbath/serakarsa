package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsCheck
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsError
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsInfo
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsWarning
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.theme.iconColors


@Composable
fun SerakarsaSnackBar(
    snackBarData: SnackbarData,
    modifier: Modifier = Modifier,
) {
    val customVisuals: SerakarsaSnackBarVisuals =
        snackBarData.visuals as SerakarsaSnackBarVisuals
    val type = customVisuals.type
    val role = when (type) {
        SnackBarType.SUCCESS -> IconRole.Action
        SnackBarType.ERROR -> IconRole.Danger
        SnackBarType.INFO -> IconRole.Neutral
        SnackBarType.WARNING -> IconRole.Warning
    }
    val colors = MaterialTheme.colorScheme.iconColors(role)

    val icon = when (type) {
        SnackBarType.SUCCESS -> MaterialSymbolsCheck
        SnackBarType.ERROR -> MaterialSymbolsError
        SnackBarType.INFO -> MaterialSymbolsInfo
        SnackBarType.WARNING -> MaterialSymbolsWarning
    }

    Surface(
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.background,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.foreground,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = snackBarData.visuals.message,
                color = colors.foreground,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )

            snackBarData.visuals.actionLabel?.let { actionLabel ->
                TextButton(onClick = {
                    snackBarData.performAction()
                }) {
                    Text(text = actionLabel, color = colors.foreground)
                }
            }
        }
    }
}

private class DummySnackBarData(

    override val visuals: SnackbarVisuals
) : SnackbarData {

    override fun performAction() {
    }

    override fun dismiss() {
    }

}

@Preview(showBackground = true)
@Composable
private fun PreviewSerakarsaSnackBar() {
    SerakarsaTheme {
        SerakarsaTheme {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Preview 1: Success
                SerakarsaSnackBar(
                    snackBarData = DummySnackBarData(
                        SerakarsaSnackBarVisuals(
                            message = "Verifikasi OTP Berhasil!",
                            type = SnackBarType.SUCCESS
                        )
                    )
                )

                // Preview 2: Error dengan Action Button
                SerakarsaSnackBar(
                    snackBarData = DummySnackBarData(
                        SerakarsaSnackBarVisuals(
                            message = "Kode OTP yang Anda masukkan salah.",
                            actionLabel = "Ulangi",
                            type = SnackBarType.ERROR
                        )
                    )
                )

                // Preview 3: Info biasa
                SerakarsaSnackBar(
                    snackBarData = DummySnackBarData(
                        SerakarsaSnackBarVisuals(
                            message = "Pembaruan aplikasi tersedia.",
                            type = SnackBarType.INFO
                        )
                    )
                )
                SerakarsaSnackBar(
                    snackBarData = DummySnackBarData(
                        SerakarsaSnackBarVisuals(
                            message = "Pembaruan aplikasi tersedia.",
                            type = SnackBarType.WARNING
                        )
                    )
                )
            }
        }
    }
}