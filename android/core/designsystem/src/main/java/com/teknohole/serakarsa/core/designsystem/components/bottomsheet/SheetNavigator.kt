package com.teknohole.serakarsa.core.designsystem.components.bottomsheet

import androidx.compose.runtime.*

@Stable
class SheetNavigator<T : Any>(root: T) {
    private val pages = mutableStateListOf(root)
    val page get() = pages.last()
    val canGoBack get() = pages.size > 1
    var pendingClose by mutableStateOf<Boolean?>(null)
        private set

    fun navigate(next: T) {
        if (page != next) pages.add(next)
    }

    fun back() {
        if (canGoBack) pages.removeAt(pages.lastIndex)
    }

    fun requestExit(close: Boolean, dirty: Boolean, dismiss: () -> Unit) {
        if (dirty) pendingClose = close
        else if (close || !canGoBack) dismiss() else back()
    }

    fun cancelExit() { pendingClose = null }
}

@Composable
fun <T : Any> rememberSheetNavigator(root: T) = remember(root) { SheetNavigator(root) }
