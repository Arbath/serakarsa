package com.teknohole.feature.auth.presentation.resetpass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.core.common.state.FormField
import com.teknohole.designsystem.components.MyTeknoholeBoxIcon
import com.teknohole.designsystem.components.MyTeknoholeFilledButton
import com.teknohole.designsystem.components.MyTeknoholeSnackBar
import com.teknohole.designsystem.components.MyTeknoholeSnackBarVisuals
import com.teknohole.designsystem.components.MyTeknoholeTextField
import com.teknohole.designsystem.components.SnackBarType
import com.teknohole.designsystem.icons.FluentuiSystemIconsPassword
import com.teknohole.designsystem.icons.arrow_back
import com.teknohole.designsystem.icons.visibility
import com.teknohole.designsystem.icons.visibility_off
import com.teknohole.designsystem.theme.MyTeknoholeTheme
import com.teknohole.designsystem.utils.asString
import com.teknohole.feature.auth.domain.model.ResetPassTextFieldType
import com.teknohole.designsystem.R as CoreR
import com.teknohole.feature.auth.R as AuthR

@Composable
fun SetNewPassScreen(
    viewModel: ResetPassViewModel,
    onNavigateLogin: () -> Unit,
    onNavigateToResetPassDone: () -> Unit,
    backLabel: String? = null
) {
    val state by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    val errorMessage = state.errorMessage?.asString()
    LaunchedEffect(
        errorMessage, state.isSuccess
    ) {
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
            onNavigateToResetPassDone()
        }

    }
    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackBarHostState) { snackBarData ->
                MyTeknoholeSnackBar(snackBarData)
            }
        }
    ) { innerPadding ->

        SetNewPassContent(
            state = state,
            onNavigateLogin = onNavigateLogin,
            onSetNewPass = viewModel::onResetPassword,
            onTextFieldChanged = viewModel::onTextFieldChanged,
            modifier = Modifier.padding(innerPadding),
            backLabel = backLabel
        )
    }
}

@Composable
private fun SetNewPassContent(
    state: ResetPassUiState,
    modifier: Modifier = Modifier,
    onNavigateLogin: () -> Unit,
    onTextFieldChanged: (String, ResetPassTextFieldType) -> Unit = { _, _ -> },
    onSetNewPass: () -> Unit,
    backLabel: String? = null
) {
    val focusManager = LocalFocusManager.current

    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.padding(
            24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MyTeknoholeBoxIcon(
                iconImageVector = FluentuiSystemIconsPassword,
                contentDescription = stringResource(AuthR.string.auth_set_new_pass_title),
                iconSize = 32,
                boxInnerPadding = 22
            )
            Spacer(Modifier.size(4.dp))
            Text(
                stringResource(AuthR.string.auth_set_new_pass_title),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                stringResource(AuthR.string.auth_set_new_pass_subtitle_instruction),
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray)
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MyTeknoholeTextField(
                value = state.password.value,
                onValueChange = { onTextFieldChanged(it, ResetPassTextFieldType.PASSWORD) },
                label = stringResource(AuthR.string.auth_label_password),
                placeholder = stringResource(AuthR.string.auth_placeholder_password),
                isError = state.password.isError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                nextFocus = {
                    focusManager.moveFocus(FocusDirection.Down)
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(
                        onClick = { isPasswordVisible = !isPasswordVisible }
                    ) {
                        Icon(
                            imageVector = if (isPasswordVisible) visibility else visibility_off,
                            contentDescription = stringResource(CoreR.string.core_cd_toggle_password_visibility),
                            tint = Color.Gray
                        )
                    }
                },
            )
            MyTeknoholeTextField(
                value = state.verifyPassword.value,
                onValueChange = { onTextFieldChanged(it, ResetPassTextFieldType.VERIFY_PASSWORD) },
                label = stringResource(AuthR.string.auth_label_confirm_password),
                placeholder = stringResource(AuthR.string.auth_placeholder_confirm_password),
                isError = state.verifyPassword.isError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                nextFocus = {
                    focusManager.clearFocus()
                },
                visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(
                        onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }
                    ) {
                        Icon(
                            imageVector = if (isConfirmPasswordVisible) visibility else visibility_off,
                            contentDescription = stringResource(CoreR.string.core_cd_toggle_password_visibility),
                            tint = Color.Gray
                        )
                    }
                },
            )
        }

        MyTeknoholeFilledButton(
            onClick = onSetNewPass,
            text = stringResource(AuthR.string.auth_btn_reset_password),
            isLoading = state.isLoading,
        )

        TextButton(
            onClick = onNavigateLogin,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.Gray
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
private fun SetNewPassContentPreview() {
    MyTeknoholeTheme {
        Scaffold(
            modifier = Modifier
        ) { innerPadding ->
            SetNewPassContent(
                state = ResetPassUiState(
                    canResend = true,
                    email = FormField(value = "netanyahoo@mail.com")
                ),
                onNavigateLogin = { },
                onSetNewPass = { },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}