package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsCheck
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsError
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsInfo
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsWarning
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme


@Composable
fun SerakarsaSnackBar(
    snackBarData: SnackbarData,
    modifier: Modifier = Modifier,
) {
    val customVisuals: SerakarsaSnackBarVisuals =
        snackBarData.visuals as SerakarsaSnackBarVisuals
    val type = customVisuals.type ?: SnackBarType.INFO

    val containerColor = when (type) {
        SnackBarType.SUCCESS -> Color(0xffF0FDF4)
        SnackBarType.ERROR -> Color(0xffFEF2F2)
        SnackBarType.INFO -> Color(0xffedf7ff)
        SnackBarType.WARNING -> Color(0xffFEFCE8)
    }

    val icon = when (type) {
        SnackBarType.SUCCESS -> MaterialSymbolsCheck
        SnackBarType.ERROR -> MaterialSymbolsError
        SnackBarType.INFO -> MaterialSymbolsInfo
        SnackBarType.WARNING -> MaterialSymbolsWarning
    }

    val onContainerColor = when (type) {
        SnackBarType.SUCCESS -> Color(0xff17803F)
        SnackBarType.ERROR -> Color(0xffBE1917)
        SnackBarType.INFO -> Color(0xff004ff4)
        SnackBarType.WARNING -> Color(0xffA15E08)
    }

    Surface(
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = onContainerColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = snackBarData.visuals.message,
                color = onContainerColor,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )

            snackBarData.visuals.actionLabel?.let { actionLabel ->
                TextButton(onClick = {
                    snackBarData.performAction()
                }) {
                    Text(text = actionLabel, color = onContainerColor)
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