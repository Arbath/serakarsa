package com.teknohole.feature.auth.presentation.resetpass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.core.common.state.FormField
import com.teknohole.designsystem.components.MyTeknoholeBoxIcon
import com.teknohole.designsystem.components.MyTeknoholeClickableText
import com.teknohole.designsystem.components.MyTeknoholeFilledButton
import com.teknohole.designsystem.components.MyTeknoholeOtpField
import com.teknohole.designsystem.components.MyTeknoholeSnackBar
import com.teknohole.designsystem.components.MyTeknoholeSnackBarVisuals
import com.teknohole.designsystem.components.SnackBarType
import com.teknohole.designsystem.icons.MaterialIconsEmail
import com.teknohole.designsystem.icons.arrow_back
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.asString
import com.teknohole.feature.auth.domain.model.ResetPassTextFieldType
import com.teknohole.designsystem.R as CoreR
import com.teknohole.feature.auth.R as AuthR

@Composable
fun VerifyPassOtpScreen(
    viewModel: ResetPassViewModel,
    onNavigateLogin: () -> Unit,
    onNavigateToSetNewPass: () -> Unit,
    backLabel: String? = null,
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
            onNavigateToSetNewPass()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackBarHostState
            ) { snackBarData ->
                MyTeknoholeSnackBar(snackBarData)
            }
        }
    ) { innerPadding ->
        VerifyPassOtpContent(
            state = state,
            onNavigateLogin = onNavigateLogin,
            onVerifyResetPassOtp = viewModel::onVerifyOtp,
            onResendOtp = {
                viewModel.onRequestResetPassOtp()
                viewModel.startTimer()
            },
            onTextFieldChanged = viewModel::onTextFieldChanged,
            modifier = Modifier.padding(innerPadding),
            backLabel = backLabel
        )
    }
}

@Composable
private fun VerifyPassOtpContent(
    state: ResetPassUiState,
    modifier: Modifier = Modifier,
    onNavigateLogin: () -> Unit,
    onTextFieldChanged: (String, ResetPassTextFieldType) -> Unit = { _, _ -> },
    onVerifyResetPassOtp: () -> Unit,
    onResendOtp: () -> Unit,
    backLabel: String? = null,
) {
    Column(
        modifier = modifier.padding(
            24.dp
        ),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        MyTeknoholeBoxIcon(
            iconImageVector = MaterialIconsEmail,
            iconSize = 32,
            boxInnerPadding = 22,
            contentDescription = stringResource(AuthR.string.auth_verify_pass_otp_title)
        )
        Spacer(Modifier.size(12.dp))
        Text(
            stringResource(AuthR.string.auth_verify_pass_otp_title),
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.size(6.dp))
        Text(
            stringResource(AuthR.string.auth_register_otp_subtitle_instruction, state.email.value),
            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
        )

        Spacer(Modifier.size(32.dp))
        MyTeknoholeOtpField(
            otpValue = state.otp.value,
            onOtpValueChanged = {
                onTextFieldChanged(it, ResetPassTextFieldType.OTP)
            },
            isError = state.otp.isError,
        )

        Spacer(Modifier.size(24.dp))
        MyTeknoholeFilledButton(
            onClick = onVerifyResetPassOtp,
            text = stringResource(AuthR.string.auth_btn_continue)
        )
        Spacer(Modifier.size(24.dp))


        if (state.canResend) MyTeknoholeClickableText(
            text = stringResource(AuthR.string.auth_register_otp_action_resend_otp),
            modifier = Modifier.align(Alignment.CenterHorizontally),
            color = MaterialTheme.colorScheme.primary,
            onClick = onResendOtp,
            enabled = !state.isLoading
        ) else Text(
            stringResource(
                AuthR.string.auth_register_otp_prompt_resend_otp,
                state.resendTimer
            ),
            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.align(Alignment.CenterHorizontally)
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
            Spacer(Modifier.size(4.dp))
            Text(backLabel ?: stringResource(AuthR.string.auth_link_back_to_login))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun VerifyPassOtpContentPreview() {
    MyTeknoholeTheme {
        Scaffold(
            modifier = Modifier
        ) { innerPadding ->
            VerifyPassOtpContent(
                state = ResetPassUiState(
                    canResend = false,
                    email = FormField(value = "netanyahoo@mail.com")
                ),
                onVerifyResetPassOtp = { },
                onNavigateLogin = { },
                onResendOtp = { },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun VerifyPassOtpContentPreviewDark() {
    MyTeknoholeTheme(darkTheme = true) {
        Scaffold(
            modifier = Modifier
        ) { innerPadding ->
            VerifyPassOtpContent(
                state = ResetPassUiState(
                    canResend = false,
                    email = FormField(value = "netanyahoo@mail.com")
                ),
                onVerifyResetPassOtp = { },
                onNavigateLogin = { },
                onResendOtp = { },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}