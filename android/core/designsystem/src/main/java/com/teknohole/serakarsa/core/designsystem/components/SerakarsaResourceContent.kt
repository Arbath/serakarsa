package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.teknohole.serakarsa.core.common.result.UiResource
import com.teknohole.serakarsa.core.common.utils.dataOrNull
import com.teknohole.serakarsa.core.designsystem.utils.asString

@Composable
fun <T : Any> SerakarsaResourceContent(
    resource: UiResource<T>,
    loading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    val data = resource.dataOrNull()
    SerakarsaAsyncContent(
        isLoading = data == null && resource is UiResource.Loading,
        loading = loading,
        modifier = modifier,
        isError = data == null && resource is UiResource.Error
    ) {
        if (data != null) {
            content(data)
        } else if (resource is UiResource.Error) {
            Text(
                text = resource.message.asString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
