package com.teknohole.feature.auth.presentation.register

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.teknohole.core.common.state.FormField
import com.teknohole.designsystem.components.MyTeknoholeBackButton
import com.teknohole.designsystem.components.MyTeknoholeClickableText
import com.teknohole.designsystem.components.MyTeknoholeFilledButton
import com.teknohole.designsystem.components.MyTeknoholeOtpField
import com.teknohole.designsystem.components.MyTeknoholeSnackBar
import com.teknohole.designsystem.components.MyTeknoholeSnackBarVisuals
import com.teknohole.designsystem.components.SnackBarType
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.asString
import com.teknohole.feature.auth.R

@Composable
fun RegisterOtpScreen(
    viewModel: RegisterOtpViewModel = hiltViewModel(),
    email: String,
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit //navigate to main screen
) {
    val state by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    val errorMessage = state.errorMessage?.asString()
    LaunchedEffect(errorMessage, state.isSuccess) {
        if (errorMessage != null) {
            snackBarHostState.showSnackbar(
                MyTeknoholeSnackBarVisuals(
                    message = errorMessage,
                    type = SnackBarType.ERROR
                )
            )
            viewModel.onSnackBarShown()
        }

        if (state.isSuccess) {
            viewModel.onSnackBarShown()
            onNavigateHome()
        }
    }

    Scaffold(
        topBar = {
            RegisterOtpAppBar(
                onNavigateBack = onNavigateBack
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackBarHostState) { snackBarData ->
                MyTeknoholeSnackBar(snackBarData)
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        RegisterOtpContent(
            modifier = Modifier.padding(innerPadding),
            email = email,
            state = state,
            onOtpChanged = viewModel::onOtpChanged,
            onVerifyClicked = viewModel::onSubmitOtp,
            onResendOtpClicked = viewModel::onResendOtpClicked
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterOtpAppBar(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit
) {
    TopAppBar(
        title = {},
        navigationIcon = {
            MyTeknoholeBackButton(
                onNavigateBack = onNavigateBack
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            navigationIconContentColor = Color.Black
        ),
        modifier = modifier
    )
}

@Composable
fun RegisterOtpContent(
    modifier: Modifier = Modifier,
    email: String,
    state: RegisterOtpUiState,
    onOtpChanged: (String) -> Unit = {},
    onVerifyClicked: () -> Unit = {},
    onResendOtpClicked: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp, top = 12.dp)
    ) {
        Text(
            text = stringResource(R.string.auth_register_otp_title),
            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.auth_register_otp_subtitle_instruction, email),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(26.dp))
        MyTeknoholeOtpField(
            otpValue = state.otp.value,
            onOtpValueChanged = onOtpChanged,
            isError = state.otp.isError || state.errorMessage != null
        )

        if (state.otp.isError || state.errorMessage != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.auth_register_otp_error_otp_not_valid),
                modifier = Modifier.align(Alignment.Start),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(32.dp))
        MyTeknoholeFilledButton(
            onClick = onVerifyClicked,
            text = stringResource(R.string.auth_register_otp_btn_verify),
            enabled = state.otp.value.length == 6,
            isLoading = state.isLoading,
        )
        Spacer(Modifier.height(12.dp))
        if (!state.canResend) Text(
            stringResource(R.string.auth_register_otp_prompt_resend_otp, state.resendTimer),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        else MyTeknoholeClickableText(
            stringResource(R.string.auth_register_otp_action_resend_otp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            onClick = onResendOtpClicked
        )
    }

}

@Preview(showBackground = true)
@Composable
private fun RegisterOtpContentPreview() {
    MyTeknoholeTheme {
        Scaffold(
            topBar = {
                RegisterOtpAppBar(
                    onNavigateBack = { }
                )
            }
        ) { innerPadding ->
            RegisterOtpContent(
                modifier = Modifier.padding(innerPadding),
                state = RegisterOtpUiState(otp = FormField(value = "1111")),
                onOtpChanged = {},
                onVerifyClicked = {},
                email = "john.c.breckinridge@altostrat.com",
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterOtpContentPreviewBlack() {
    MyTeknoholeTheme(darkTheme = true) {
        Scaffold(
            topBar = {
                RegisterOtpAppBar(
                    onNavigateBack = { }
                )
            }
        ) { innerPadding ->
            RegisterOtpContent(
                modifier = Modifier.padding(innerPadding),
                state = RegisterOtpUiState(otp = FormField(value = "1111")),
                onOtpChanged = {},
                onVerifyClicked = {},
                email = "john.c.breckinridge@altostrat.com",
            )
        }
    }
}