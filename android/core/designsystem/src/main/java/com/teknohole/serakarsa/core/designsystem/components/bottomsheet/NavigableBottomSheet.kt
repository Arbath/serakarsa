package com.teknohole.serakarsa.core.designsystem.components.bottomsheet

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T : Any> NavigableBottomSheet(
    navigator: SheetNavigator<T>,
    title: (T) -> String,
    onDismiss: () -> Unit,
    dirty: Boolean = false,
    busy: Boolean = false,
    content: @Composable (T) -> Unit
) {
    val exit by rememberUpdatedState<(Boolean) -> Unit> { close ->
        if (!busy) navigator.requestExit(close, dirty, onDismiss)
    }
    val blockHide by rememberUpdatedState(dirty || busy)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { value ->
            if (value == SheetValue.Hidden && blockHide) {
                exit(true)
                false
            } else true
        }
    )
    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = { exit(true) },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        BackHandler { exit(false) }
        Column(Modifier.fillMaxWidth().imePadding().padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (navigator.canGoBack) {
                    TextButton(onClick = { exit(false) }, enabled = !busy) { Text("Kembali") }
                }
                Text(title(navigator.page), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { exit(true) }, enabled = !busy) { Text("Tutup") }
            }
            AnimatedContent(
                targetState = navigator.page,
                transitionSpec = {
                    val direction = if (navigator.canGoBack) AnimatedContentTransitionScope.SlideDirection.Left
                        else AnimatedContentTransitionScope.SlideDirection.Right
                    slideIntoContainer(direction) togetherWith slideOutOfContainer(direction)
                },
                label = "Sheet page"
            ) { page ->
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) { content(page) }
            }
        }
    }
    navigator.pendingClose?.let { close ->
        DiscardChangesDialog(
            onDiscard = {
                navigator.cancelExit()
                navigator.requestExit(close, false, onDismiss)
            },
            onContinue = navigator::cancelExit
        )
    }
}
