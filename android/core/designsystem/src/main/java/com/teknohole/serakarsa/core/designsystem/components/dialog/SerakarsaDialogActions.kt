package com.teknohole.serakarsa.core.designsystem.components.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions

@Composable
fun SerakarsaDialogActions(content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(Dimensions.contentPadding),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.itemGap, Alignment.End),
        verticalArrangement = Arrangement.spacedBy(Dimensions.itemGap)
    ) {
        content()
    }
}
