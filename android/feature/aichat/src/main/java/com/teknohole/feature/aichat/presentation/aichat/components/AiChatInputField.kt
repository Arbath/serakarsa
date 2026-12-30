package com.teknohole.feature.aichat.presentation.aichat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.icons.MaterialSymbolsSend
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.myTeknoholeCardShadow
import com.teknohole.feature.aichat.R

@Composable
fun AiChatInputField(
    modifier: Modifier = Modifier,
    text: String,
    onValueChange: (String) -> Unit,
    onSendClick: () -> Unit = {},
    isSending: Boolean,
) {


    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextField(
            value = text,
            onValueChange = onValueChange,
            maxLines = 3,
            placeholder = { Text("Tanyakan sesuatu...") },

            modifier = Modifier
                .fillMaxWidth()
                .myTeknoholeCardShadow()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    shape = MaterialTheme.shapes.medium
                ),

            shape = MaterialTheme.shapes.medium,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
            ),

            trailingIcon = {
                val isCanSend = text.isNotBlank() && !isSending
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            color = if (isCanSend) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            }
                        )
                        .clickable(enabled = isCanSend) {
                            onSendClick()
                        }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = MaterialSymbolsSend,
                        contentDescription = stringResource(R.string.ai_chat_input_cd_send_message),
                        tint = if (isCanSend) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AiChatInputFieldPreview() {
    MyTeknoholeTheme {

        Box(Modifier.padding(12.dp)) {
            AiChatInputField(
                text = "",
                onValueChange = {},
                onSendClick = {},
                isSending = false,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiChatInputFieldPreviewDark() {
    MyTeknoholeTheme(
        darkTheme = true
    ) {
        Box(Modifier.padding(12.dp)) {
            AiChatInputField(
                text = "",
                onValueChange = {},
                onSendClick = {},
                isSending = false,
            )
        }
    }
}
