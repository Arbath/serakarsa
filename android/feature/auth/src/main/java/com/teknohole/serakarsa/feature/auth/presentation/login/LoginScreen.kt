package com.teknohole.serakarsa.feature.auth.presentation.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.teknohole.serakarsa.core.designsystem.R as CoreR
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaClickableText
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaFilledButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBar
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBarVisuals
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaTextField
import com.teknohole.serakarsa.core.designsystem.components.SnackBarType
import com.teknohole.serakarsa.core.designsystem.icons.visibility
import com.teknohole.serakarsa.core.designsystem.icons.visibility_off
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.feature.auth.R as AuthR
import com.teknohole.serakarsa.feature.auth.domain.model.LoginResult

@Composable
fun LoginScreen(
    viewModel: AuthViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit,
    onNavigateToRegisterOtp: (email: String, registrationId: String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    val errorMessageText = state.errorMessage?.asString()

    LaunchedEffect(errorMessageText) {
        if (errorMessageText != null) {
            snackBarHostState.showSnackbar(
                SerakarsaSnackBarVisuals(
                    message = errorMessageText,
                    type = SnackBarType.ERROR
                )
            )
            viewModel.onSnackBarShown()
        }
    }

    LaunchedEffect(state.loginResult) {
        val result = state.loginResult ?: return@LaunchedEffect
        viewModel.onNavigationHandled()
        when (result) {
            LoginResult.Authenticated -> onNavigateToHome()
            is LoginResult.RequiresVerification ->
                onNavigateToRegisterOtp(result.email, result.registrationId)
        }
    }

    Scaffold(
        topBar = {
            LoginAppBar()
        },
        snackbarHost = {
            SnackbarHost(hostState = snackBarHostState) { snackBarData ->
                SerakarsaSnackBar(snackBarData = snackBarData)
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        LoginContent(
            state = state,
            onNavigateToRegister = onNavigateToRegister,
            onEmailChanged = viewModel::onEmailChanged,
            onPasswordChanged = viewModel::onPasswordChanged,
            onLoginClicked = viewModel::onLoginClicked,
            onNavigateToForgotPassword = onNavigateToForgotPassword,
            modifier = Modifier.padding(innerPadding)
        )
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginAppBar(
    modifier: Modifier = Modifier
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(CoreR.drawable.app_logo),
                    contentDescription = stringResource(
                        CoreR.string.core_cd_app_logo
                    ),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(CoreR.string.core_app_name),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }
    )
}

@Composable
fun LoginContent(
    state: LoginUiState,
    modifier: Modifier = Modifier,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onEmailChanged: (String) -> Unit = {},
    onPasswordChanged: (String) -> Unit = {},
    onLoginClicked: () -> Unit = {},

    ) {
    var isPasswordVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp, top = 12.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            Column {
                Text(
                    text = stringResource(AuthR.string.auth_login_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(Dimensions.itemGap))
                Text(
                    text = stringResource(AuthR.string.auth_login_subtitle_instruction),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(Dimensions.sectionGap))

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SerakarsaTextField(
                value = state.email.value,
                onValueChange = onEmailChanged,
                label = stringResource(AuthR.string.auth_label_email),
                placeholder = stringResource(AuthR.string.auth_placeholder_email),
                isError = state.email.isError,
                errorMessage = state.email.error?.asString(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                nextFocus = {
                    focusManager.moveFocus(FocusDirection.Next)
                }
            )
            SerakarsaTextField(
                value = state.password.value,
                onValueChange = onPasswordChanged,
                label = stringResource(AuthR.string.auth_label_password),
                placeholder = stringResource(AuthR.string.auth_placeholder_password),
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) visibility else visibility_off,
                            contentDescription = stringResource(CoreR.string.core_cd_toggle_password_visibility),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                isError = state.password.isError,
                errorMessage = state.password.error?.asString(),
            )

            SerakarsaClickableText(
                stringResource(AuthR.string.auth_login_link_reset_pass), modifier = Modifier
                    .align(Alignment.End),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                onClick = onNavigateToForgotPassword
            )
            SerakarsaFilledButton(
                onClick = {
                    onLoginClicked()
                },
                text = stringResource(AuthR.string.auth_login_btn_login),
                isLoading = state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(Dimensions.contentPadding))

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(AuthR.string.auth_login_prompt_dont_have_account),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(4.dp))
            SerakarsaClickableText(
                stringResource(AuthR.string.auth_link_register),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                onClick = onNavigateToRegister
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoginContentPreview() {
    SerakarsaTheme {
        Scaffold(
            topBar = {
                LoginAppBar()
            },
            modifier = Modifier
        ) { innerPadding ->
            LoginContent(
                state = LoginUiState(),
                onNavigateToRegister = {},
                onNavigateToForgotPassword = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
