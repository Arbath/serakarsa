package com.teknohole.serakarsa.core.designsystem.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.teknohole.serakarsa.core.common.utils.UiText

@Composable
fun UiText.asString(): String {
    return when (this) {
        is UiText.DynamicString -> value
        is UiText.StringResource -> stringResource(resId, *args)
    }
}