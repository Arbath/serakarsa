package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun SerakarsaDropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    destructive: Boolean = false,
) {
    val colorScheme = MaterialTheme.colorScheme

    //menggunakan warna error untuk aksi destructive
    val contentColor = if (destructive) {
        colorScheme.error
    } else {
        Color.Unspecified
    }

    DropdownMenuItem(
        text = {
            Text(text, style = MaterialTheme.typography.labelLarge)
        },
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = {
            leadingIcon?.let { icon ->
                Icon(
                    imageVector = icon,
                    contentDescription = null
                )
            }
        },
        trailingIcon = trailingContent,
        colors = MenuDefaults.itemColors(
            textColor = contentColor,
            leadingIconColor = contentColor
        ),
        contentPadding = PaddingValues(
            horizontal = 16.dp,
            vertical = 4.dp
        )
    )
}