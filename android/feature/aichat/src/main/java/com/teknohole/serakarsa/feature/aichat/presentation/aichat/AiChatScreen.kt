package com.teknohole.serakarsa.feature.aichat.presentation.aichat

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.feature.aichat.R
import com.teknohole.serakarsa.feature.aichat.domain.model.request.AiChatSendRequest
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.components.AiChatDeleteHistoriesDialog
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.components.AiChatInputField
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.components.AiChatListContent
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.components.AiChatTopAppBar


@Composable
fun AiChatScreen(
    modifier: Modifier = Modifier,
    viewModel: AiChatViewModel = hiltViewModel(),
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDeleteHistoriesDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var deleteWasInProgress by remember {
        mutableStateOf(false)
    }
    LaunchedEffect(state.isDeletingHistories) {
        if (state.isDeletingHistories) {
            deleteWasInProgress = true

        } else if (deleteWasInProgress) {
            deleteWasInProgress = false
            showDeleteHistoriesDialog = false
        }
    }

    SerakarsaTheme {
        Scaffold(
            topBar = {
                AiChatTopAppBar(onBackClick = onBackClick, onDeleteClick = {
                    if (!state.isSending && !state.isLoading) showDeleteHistoriesDialog = true
                })
            }
        ) { innerPadding ->
            AiChatScreenContent(
                modifier = modifier.padding(innerPadding),
                state = state,
                onTextChange = viewModel::onInputTextChange,
                onSendClick = { viewModel.sendMessage() }
            )
        }
        AiChatDeleteHistoriesDialog(
            visible = showDeleteHistoriesDialog,
            onDismissRequest = {

                showDeleteHistoriesDialog = false
            },
            onConfirm = {
                viewModel.deleteHistories()
            },
            isDeleting = state.isDeletingHistories
        )
    }

}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
private fun AiChatScreenContent(
    modifier: Modifier = Modifier,
    state: AiChatUiState,
    onTextChange: (String) -> Unit = {},
    onSendClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surface
            )
            .fillMaxSize()
            .imePadding()
            .padding(
                vertical = 4.dp, horizontal = 16.dp
            )
    ) {
        Column(
            modifier = Modifier
        ) {
            Spacer(Modifier.size(8.dp))
            AiChatListContent(
                chatMessages = state.chatMessages, modifier = Modifier.weight(1f),
                isHistoryLoaded = !state.isLoading
            )
            Spacer(Modifier.size(8.dp))
            val tooLong = !AiChatSendRequest.isWithinLimit(state.inputText.value.trim())
            val error = if (tooLong) {
                stringResource(R.string.ai_chat_message_too_long, AiChatSendRequest.MAX_LENGTH)
            } else state.errorMessage?.asString()
            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            AiChatInputField(
                text = state.inputText.value,
                onValueChange = onTextChange,
                isSending = state.isSending || state.isLoading || state.isDeletingHistories || tooLong,
                onSendClick = onSendClick,
            )

        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AiChatScreenPreview() {
    SerakarsaTheme {
        Scaffold(
            topBar = { AiChatTopAppBar(onBackClick = {}) }
        ) { innerPadding ->
            AiChatScreenContent(modifier = Modifier.padding(innerPadding), state = AiChatUiState())
        }
    }
}
