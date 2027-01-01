package com.teknohole.serakarsa.feature.auth.presentation.register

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.common.state.FormField
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBackButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaClickableText
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaFilledButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaOtpField
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBar
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBarVisuals
import com.teknohole.serakarsa.core.designsystem.components.SnackBarType
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.feature.auth.R

@Composable
fun RegisterOtpViewModel.RegisterOtpScreen(
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit //navigate to main screen{}
) {
    val state by this.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    val errorMessage = state.errorMessage?.asString()
    val resendSuccessMessage = stringResource(
R.string.auth_register_otp_resend_success
    )

    LaunchedEffect(state.isVerifySuccess) {
        if (state.isVerifySuccess) {
            this@RegisterOtpScreen.onVerificationHandled()
            onNavigateHome()
        }
    }

    LaunchedEffect(errorMessage, state.isResendSuccess) {
       when {
           errorMessage != null -> {
               snackBarHostState.showSnackbar(
                   SerakarsaSnackBarVisuals(
                       message = errorMessage,
                       type = SnackBarType.ERROR
                   )
               )
               this@RegisterOtpScreen.onSnackBarShown()
           }

           state.isResendSuccess -> {
               snackBarHostState.showSnackbar(
                   SerakarsaSnackBarVisuals(
                       message = resendSuccessMessage,
                       type = SnackBarType.SUCCESS
                   )
               )
               this@RegisterOtpScreen.onSnackBarShown()
           }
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
                SerakarsaSnackBar(snackBarData)
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        state.RegisterOtpContent(
            modifier = Modifier.padding(innerPadding),
            onOtpChanged = this::onOtpChanged,
            onVerifyClicked = this::onSubmitOtp,
            onResendOtpClicked = this::onResendOtpClicked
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
            SerakarsaBackButton(
                onNavigateBack = onNavigateBack
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        modifier = modifier
    )
}

@Composable
fun RegisterOtpUiState.RegisterOtpContent(
    modifier: Modifier = Modifier,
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
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(Modifier.height(Dimensions.itemGap))
        Text(
            text = stringResource(R.string.auth_register_otp_subtitle_instruction, this@RegisterOtpContent.email),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimensions.sectionGap))
        SerakarsaOtpField(
            otpValue = otp.value,
            onOtpValueChanged = onOtpChanged,
            isError = otp.isError || errorMessage != null
        )

        if (otp.isError || errorMessage != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.auth_register_otp_error_otp_not_valid),
                modifier = Modifier.align(Alignment.Start),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(Dimensions.sectionGap))
        SerakarsaFilledButton(
            onClick = onVerifyClicked,
            text = stringResource(R.string.auth_register_otp_btn_verify),
            enabled = otp.value.length == 6 && !isLoading && !isResending,
            isLoading = isLoading,
        )
        Spacer(Modifier.height(12.dp))
        if (!canResend) Text(
            stringResource(R.string.auth_register_otp_prompt_resend_otp, resendTimer),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        else SerakarsaClickableText(
            stringResource(R.string.auth_register_otp_action_resend_otp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            enabled = !isResending && !isLoading,
            onClick = onResendOtpClicked
        )
    }

}

@Preview(showBackground = true)
@Composable
private fun RegisterOtpContentPreview() {
    SerakarsaTheme {
        Scaffold(
            topBar = {
                RegisterOtpAppBar(
                    onNavigateBack = { }
                )
            }
        ) { innerPadding ->
            RegisterOtpUiState(
                otp = FormField(value = "1111"),
                email = "testing@gmail.com"
            ).RegisterOtpContent(
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
