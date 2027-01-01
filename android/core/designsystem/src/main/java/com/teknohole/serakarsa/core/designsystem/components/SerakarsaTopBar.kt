package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsNotifications
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SerakarsaTopBar(
    title: String,
    actionContentDescription: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onActionClick: () -> Unit = {},
    actionIcon: ImageVector? = null,
    /** Konten aksi kustom (mis. ikon dengan badge); menggantikan [actionIcon]. */
    actionContent: (@Composable () -> Unit)? = null
) {
    TopAppBar(
        modifier = modifier.shadow(
            elevation = 2.dp,
            spotColor = Color.Black,
            ambientColor = Color.White
        ),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        navigationIcon = {
            SerakarsaLogo(
                modifier = Modifier.padding(start = 12.dp)
            )
        },
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        },
        actions = {
            IconButton(
                onClick = onActionClick,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                if (actionContent != null) {
                    actionContent()
                } else if (actionIcon != null) {
                    Icon(
                        imageVector = actionIcon,
                        contentDescription = actionContentDescription,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun SerakarsaTopBarPreview() {
    SerakarsaTheme {
        SerakarsaTopBar(
            title = "Serakarsa",
            subtitle = "SUBTITLE",
            actionIcon = MaterialSymbolsNotifications,
            actionContentDescription = "Notifikasi"
        )
    }
}
