package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaEmptyState
import com.teknohole.serakarsa.core.designsystem.icons.LucideBotMessageSquare
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.feature.aichat.R

@Composable
fun AiChatEmptyState(
    modifier: Modifier = Modifier,
) {
    SerakarsaEmptyState(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        icon = LucideBotMessageSquare,
        title = stringResource(R.string.aichat_empty_title),
        description = stringResource(R.string.aichat_empty_hint)
    )
}

@Preview(showBackground = true)
@Composable
private fun AiChatEmptyStatePreview() {
    SerakarsaTheme {
        AiChatEmptyState()
    }
}
