package com.teknohole.feature.auth.presentation.resetpass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.designsystem.components.MyTeknoholeBoxIcon
import com.teknohole.designsystem.components.MyTeknoholeFilledButton
import com.teknohole.designsystem.components.MyTeknoholeSnackBar
import com.teknohole.designsystem.components.MyTeknoholeSnackBarVisuals
import com.teknohole.designsystem.components.MyTeknoholeTextField
import com.teknohole.designsystem.components.SnackBarType
import com.teknohole.designsystem.icons.FluentuiSystemIconsPasswordReset
import com.teknohole.designsystem.icons.arrow_back
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.asString
import com.teknohole.feature.auth.domain.model.ResetPassTextFieldType
import com.teknohole.designsystem.R as CoreR
import com.teknohole.feature.auth.R as AuthR

@Composable
fun RequestPassOtpScreen(
    viewModel: ResetPassViewModel,
    onNavigateLogin: () -> Unit,
    onNavigateToVerifyPasOtp: () -> Unit,
    backLabel: String? = null,
    title: String? = null,
    subtitle: String? = null
) {
    val state by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    val errorMessage = state.errorMessage?.asString()
    LaunchedEffect(errorMessage, state.isSuccess) {
        if (errorMessage != null) {
            snackBarHostState.showSnackbar(
                MyTeknoholeSnackBarVisuals(
                    message = errorMessage, type = SnackBarType.ERROR
                )
            )
            viewModel.onSnackBarShown()
        }

        if (state.isSuccess) {
            viewModel.onSnackBarShown()
            onNavigateToVerifyPasOtp()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackBarHostState) { snackBarData ->
                MyTeknoholeSnackBar(snackBarData)
            }
        }
    ) { innerPadding ->
        RequestPassOtpContent(
            state = state,
            onNavigateLogin = onNavigateLogin,
            onRequestResetPassOtp = viewModel::onRequestResetPassOtp,
            onTextFieldChanged = viewModel::onTextFieldChanged,
            modifier = Modifier.padding(innerPadding),
            backLabel = backLabel,
            title = title,
            subtitle = subtitle
        )
    }
}

@Composable
private fun RequestPassOtpContent(
    state: ResetPassUiState,
    modifier: Modifier = Modifier,
    onNavigateLogin: () -> Unit,
    onTextFieldChanged: (String, ResetPassTextFieldType) -> Unit = { _, _ -> },
    onRequestResetPassOtp: () -> Unit,
    backLabel: String? = null,
    title: String? = null,
    subtitle: String? = null,
) {

    Column(
        modifier = modifier.padding(
            24.dp
        ),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        MyTeknoholeBoxIcon(
            iconImageVector = FluentuiSystemIconsPasswordReset,
            iconSize = 32,
            boxInnerPadding = 22,
            contentDescription = title ?: stringResource(AuthR.string.auth_reset_pass_title)
        )
        Spacer(Modifier.size(12.dp))
        Text(
            title ?: stringResource(AuthR.string.auth_reset_pass_title),
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.size(6.dp))
        Text(
            subtitle ?: stringResource(AuthR.string.auth_reset_pass_subtitle_instruction),
            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
        )

        Spacer(Modifier.size(32.dp))
        MyTeknoholeTextField(
            value = state.email.value,
            onValueChange = { onTextFieldChanged(it, ResetPassTextFieldType.EMAIL) },
            label = stringResource(AuthR.string.auth_label_email),
            placeholder = stringResource(AuthR.string.auth_placeholder_email),
            errorMessage = state.email.error?.asString(),
            isError = state.email.isError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = androidx.compose.ui.text.input.ImeAction.Done,
            ),
        )

        Spacer(Modifier.size(24.dp))
        MyTeknoholeFilledButton(
            onClick = onRequestResetPassOtp,
            text = stringResource(AuthR.string.auth_btn_reset_password),
            isLoading = state.isLoading
        )
        Spacer(Modifier.size(24.dp))
        TextButton(
            onClick = onNavigateLogin,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally),
            enabled = !state.isLoading
        ) {
            Icon(
                arrow_back,
                contentDescription = stringResource(CoreR.string.core_cd_btn_back),
            )
            Text(backLabel ?: stringResource(AuthR.string.auth_link_back_to_login))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RequestPassOtpContentPreview() {
    MyTeknoholeTheme {
        Scaffold(
            modifier = Modifier
        ) { innerPadding ->
            RequestPassOtpContent(
                state = ResetPassUiState(),
                onRequestResetPassOtp = { },
                onNavigateLogin = { },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RequestPassOtpContentPreviewDark() {
    MyTeknoholeTheme(darkTheme = true) {
        Scaffold(
            modifier = Modifier
        ) { innerPadding ->
            RequestPassOtpContent(
                state = ResetPassUiState(),
                onRequestResetPassOtp = { },
                onNavigateLogin = { },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}