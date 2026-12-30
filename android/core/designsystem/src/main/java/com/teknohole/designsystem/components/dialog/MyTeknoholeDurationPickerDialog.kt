package com.teknohole.designsystem.components.dialog

import android.os.Build
import android.util.TypedValue
import android.widget.EditText
import android.widget.NumberPicker
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.teknohole.designsystem.theme.MyTeknoholeTheme


@Composable
fun MyTeknoholeDurationPickerDialog(
    initialDurationSeconds: Long = 0L,
    maxHours: Int = 99,
    onDismiss: () -> Unit,
    onDurationSelected: (Long) -> Unit,
) {
    require(maxHours >= 0) {
        "maxHours tidak boleh kurang dari 0"
    }

    val maxDurationSeconds = maxHours.toLong() * 3600L + 3599L
    val safeInitialDuration = initialDurationSeconds.coerceIn(
        minimumValue = 0L,
        maximumValue = maxDurationSeconds
    )

    var selectedHours by remember(safeInitialDuration) {
        mutableIntStateOf((safeInitialDuration / 3600).toInt())
    }

    var selectedMinutes by remember(safeInitialDuration) {
        mutableIntStateOf(((safeInitialDuration % 3600L) / 60L).toInt())
    }

    var selectedSeconds by remember(safeInitialDuration) {
        mutableIntStateOf((safeInitialDuration % 60L).toInt())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Atur Durasi",
                style = MaterialTheme.typography.titleLarge

            )
        },

        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    "Tentukan durasi operasi",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DurationNumberPicker(
                        value = selectedHours,
                        maxValue = maxHours,
                        modifier = Modifier.weight(1f),
                        label = "Jam",
                        onValueChange = { selectedHours = it }
                    )
                    DurationNumberPicker(
                        value = selectedMinutes,
                        maxValue = 59,
                        modifier = Modifier.weight(1f),
                        label = "Menit",
                        onValueChange = { selectedMinutes = it }
                    )
                    DurationNumberPicker(
                        value = selectedSeconds,
                        maxValue = 59,
                        modifier = Modifier.weight(1f),
                        label = "Detik",
                        onValueChange = { selectedSeconds = it }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val totalSeconds =
                        selectedHours * 3600L + selectedMinutes * 60L + selectedSeconds
                    onDurationSelected(totalSeconds)
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MaterialTheme.colorScheme.outline)
            }
        }
    )
}

@Composable
private fun DurationNumberPicker(
    value: Int,
    maxValue: Int,
    label: String,
    modifier: Modifier = Modifier,
    onValueChange: (Int) -> Unit
) {
    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val textSizePx = with(LocalDensity.current) { 20.sp.toPx() }

    val currentOnValueChange by rememberUpdatedState(onValueChange)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp),
            factory = { context ->
                NumberPicker(context).apply {
                    minValue = 0
                    this.maxValue = maxValue
                    this.value = value

                    wrapSelectorWheel = label != "Jam"

                    setFormatter { number ->
                        number.toString().padStart(2, '0')
                    }

                    applyPickerTextStyle(textSizePx = textSizePx, textColorInt = textColor)

                    descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS

                    setOnValueChangedListener { _, _, newValue ->
                        currentOnValueChange(newValue)
                    }
                }
            },
            update = { picker ->
                if (picker.value != value) {
                    picker.value = value
                }

                if (picker.maxValue != maxValue) {
                    picker.maxValue = maxValue
                }
            }
        )
    }
}

private fun NumberPicker.applyPickerTextStyle(
    textSizePx: Float,
    textColorInt: Int,
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        textSize = textSizePx
        textColor = textColorInt
    } else {
        for (index in 0 until childCount) {
            val input = getChildAt(index) as? EditText ?: continue
            input.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSizePx)
            input.setTextColor(textColorInt)
        }
    }
}


@Preview(
    name = "Duration Picker Light",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun MyTeknoholeDurationPickerDialogPreview() {
    MyTeknoholeTheme {
        MyTeknoholeDurationPickerDialog(
            // Preview menampilkan durasi awal 1 jam 30 menit 45 detik.
            initialDurationSeconds = 5445L,
            maxHours = 99,
            onDismiss = {},
            onDurationSelected = {}
        )
    }
}


@Preview(
    name = "Duration Picker Dark",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun MyTeknoholeDurationPickerDialogDarkPreview() {
    MyTeknoholeTheme(darkTheme = true) {
        MyTeknoholeDurationPickerDialog(
            // Gunakan nilai awal yang sama untuk membandingkan tema.
            initialDurationSeconds = 5445L,
            maxHours = 99,
            onDismiss = {},
            onDurationSelected = {}
        )
    }
}