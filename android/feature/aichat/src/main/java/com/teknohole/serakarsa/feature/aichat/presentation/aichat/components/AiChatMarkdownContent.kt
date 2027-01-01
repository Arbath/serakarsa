package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.State as MarkdownParseState

@Composable
fun AiChatMarkdownContent(
    markdownState: MarkdownParseState,
    modifier: Modifier = Modifier
) {


    val markdownColors = markdownColor(
        text = MaterialTheme.colorScheme.onSurface,
        codeBackground = MaterialTheme.colorScheme.surfaceContainerLow,
        inlineCodeBackground = MaterialTheme.colorScheme.surfaceContainerLow,
        dividerColor = MaterialTheme.colorScheme.outlineVariant
    )


    val markdownTypography = markdownTypography(
        text = MaterialTheme.typography.bodyMedium,
        paragraph = MaterialTheme.typography.bodyMedium,
        h1 = MaterialTheme.typography.titleMedium,
        h2 = MaterialTheme.typography.titleSmall,
        h3 = MaterialTheme.typography.bodyLarge,
        h4 = MaterialTheme.typography.bodyMedium,
        h5 = MaterialTheme.typography.bodySmall,
        h6 = MaterialTheme.typography.labelSmall,
        list = MaterialTheme.typography.bodyMedium
    )

    Markdown(
        markdownState,
        colors = markdownColors,
        typography = markdownTypography,
        modifier = modifier
    )
}