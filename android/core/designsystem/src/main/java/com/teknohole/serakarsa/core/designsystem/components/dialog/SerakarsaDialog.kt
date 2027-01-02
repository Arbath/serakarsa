package com.teknohole.serakarsa.core.designsystem.components.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SerakarsaDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    maxWidth: Dp = 420.dp,
    shape: Shape = MaterialTheme.shapes.medium,
    properties: DialogProperties = DialogProperties(),
    content: @Composable ColumnScope.() -> Unit

) {
    if (!visible) return

    val isPreview = LocalInspectionMode.current

    if (isPreview) {
        SerakarsaDialogSurface(
            modifier = modifier,
            maxWidth = maxWidth,
            shape = shape,
            content = content
        )
    } else {

        BasicAlertDialog(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            properties = properties
        ) {
            SerakarsaDialogSurface(
                modifier = modifier,
                maxWidth = maxWidth,
                shape = shape,
                content = content
            )
        }
    }
}

@Composable
private fun SerakarsaDialogSurface(
    modifier: Modifier = Modifier,
    maxWidth: Dp,
    shape: Shape,
    content: @Composable ColumnScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = maxWidth),
        shape = shape,
        color = colorScheme.surfaceContainerLow,
        contentColor = colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = colorScheme.outlineVariant.copy(alpha = 0.06f)
        ),
        tonalElevation = 0.dp,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), content = content)
    }
}