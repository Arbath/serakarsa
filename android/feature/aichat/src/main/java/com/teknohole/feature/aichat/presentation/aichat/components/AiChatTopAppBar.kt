package com.teknohole.feature.aichat.presentation.aichat.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.components.MyTeknoholeBackButton
import com.teknohole.designsystem.components.MyTeknoholeDropdownMenu
import com.teknohole.designsystem.components.MyTeknoholeDropdownMenuItem
import com.teknohole.designsystem.icons.MaterialSymbolsDeleteSweep
import com.teknohole.designsystem.icons.MaterialSymbolsMoreVert
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.feature.aichat.R
import com.teknohole.designsystem.R as CoreR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiChatTopAppBar(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    onDeleteClick: () -> Unit = {}
) {
    TopAppBar(
        modifier = modifier.dropShadow(
            shape = RectangleShape,
            shadow = Shadow(
                radius = 8.dp,
                offset = DpOffset(x = 0.dp, y = 1.dp),
                color = Color.Black,
                spread = 0.dp,
                alpha = 0.04f
            )
        ),
        title = {
            Text(
                stringResource(R.string.aichat_topbar_title_main),
                style = MaterialTheme.typography.titleLarge
            )
        },
        navigationIcon = {
            MyTeknoholeBackButton(
                onNavigateBack = onBackClick
            )
        },

        actions = {
            var expanded by remember { mutableStateOf(false) }

            MyTeknoholeDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                anchor = {
                    IconButton(
                        onClick = { expanded = true }
                    ) {
                        Icon(
                            MaterialSymbolsMoreVert,
                            contentDescription = stringResource(CoreR.string.core_cd_btn_more)
                        )
                    }
                }
            ) {
                MyTeknoholeDropdownMenuItem(
                    text = "Hapus semua pesan",
                    leadingIcon = MaterialSymbolsDeleteSweep,
                    onClick = {
                        expanded = false
                        onDeleteClick()
                    },
                    destructive = true
                )
            }
        }
    )
}

@Preview(showSystemUi = true)
@Composable
private fun AiChatTopAppBarPreview() {
    MyTeknoholeTheme {
        Scaffold(
            topBar = {
                AiChatTopAppBar(
                    onBackClick = { }
                )
            }
        ) { innerPadding ->
            Text("AiChatTopAppBarPreview", Modifier.padding(innerPadding))
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun AiChatTopAppBarPreviewDark() {
    MyTeknoholeTheme(darkTheme = true) {
        Scaffold(
            topBar = {
                AiChatTopAppBar(
                    onBackClick = { }
                )
            }
        ) { innerPadding ->
            Text("AiChatTopAppBarPreview", Modifier.padding(innerPadding))
        }
    }
}