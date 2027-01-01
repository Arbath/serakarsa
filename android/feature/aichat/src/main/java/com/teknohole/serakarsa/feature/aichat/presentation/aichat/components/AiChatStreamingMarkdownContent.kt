package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components


import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberStreamingMarkdownState

@Composable
fun AiChatMarkdownStreamingContent(
    text: String,
    modifier: Modifier = Modifier
) {
    val streamingMarkdownState = rememberStreamingMarkdownState()

    val latestText by rememberUpdatedState(text)

    LaunchedEffect(Unit) {
        var processedLength = 0

        snapshotFlow { latestText }
            .collect { currentText ->
                if (currentText.length > processedLength) {
                    val newChunk = currentText.substring(processedLength)
                    streamingMarkdownState.append(newChunk)
                    processedLength = currentText.length
                }
            }

    }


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
        streamingMarkdownState = streamingMarkdownState,
        colors = markdownColors,
        typography = markdownTypography,
        modifier = modifier
    )
}