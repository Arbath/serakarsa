package com.teknohole.serakarsa.feature.auth.presentation.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teknohole.serakarsa.core.common.domain.Gender
import com.teknohole.serakarsa.core.designsystem.R as CoreR
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBackButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaClickableText
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaDatePicker
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaFilledButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaRadioButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBar
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBarVisuals
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaTextField
import com.teknohole.serakarsa.core.designsystem.components.SnackBarType
import com.teknohole.serakarsa.core.designsystem.icons.event
import com.teknohole.serakarsa.core.designsystem.icons.visibility
import com.teknohole.serakarsa.core.designsystem.icons.visibility_off
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.feature.auth.R as AuthR
import com.teknohole.serakarsa.feature.auth.domain.model.RegisterTextFieldType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RegisterViewModel.RegisterScreen(
    onNavigateBack: () -> Unit,
    onNavigateToVerifyOtp: () -> Unit,
) {
    val state by uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    val errorMessage = state.errorMessage?.asString()
    LaunchedEffect(errorMessage, state.isSuccess) {
        if (errorMessage != null) {
            snackBarHostState.showSnackbar(
                SerakarsaSnackBarVisuals(
                    message = errorMessage,
                    type = SnackBarType.ERROR
                )
            )
            onSnackBarShown()
        }

        if (state.isSuccess) {
            onSnackBarShown()
            onNavigateToVerifyOtp()
        }
    }


    Scaffold(
        topBar = {
            RegisterAppBar(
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
        state.RegisterContent(
            modifier = Modifier.padding(innerPadding),
            onNavigateBack = onNavigateBack,
            onTextFieldChanged = this::onTextFieldChanged,
            onGenderChanged = this::onGenderChanged,
            onBirthdayChanged = this::onBirthdayChanged,
            onRegisterClicked = this::onRegisterClicked,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterAppBar(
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
fun RegisterUiState.RegisterContent(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
    onTextFieldChanged: (String, RegisterTextFieldType) -> Unit = { _, _ -> },
    onGenderChanged: (Gender) -> Unit = {},
    onBirthdayChanged: (Date) -> Unit = {},
    onRegisterClicked: () -> Unit = {},

    ) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val birthDayText = birthday?.let { dateFormat.format(it) } ?: ""

    var isPasswordVisible by remember { mutableStateOf(false) }
    var isVerifyPasswordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp, top = 12.dp)
            .verticalScroll(
                scrollState
            )
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(AuthR.string.auth_register_title_sign_up),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = stringResource(AuthR.string.auth_register_subtitle_instruction),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(Dimensions.sectionGap))
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SerakarsaTextField(
                value = firstName.value,
                onValueChange = { onTextFieldChanged(it, RegisterTextFieldType.FIRST_NAME) },
                label = stringResource(AuthR.string.auth_label_first_name),
                placeholder = stringResource(AuthR.string.auth_placeholder_first_name),
                isError = firstName.isError,
                errorMessage = firstName.error?.asString(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                nextFocus = {
                    focusManager.moveFocus(FocusDirection.Next)
                }
            )
            SerakarsaTextField(
                value = lastName.value,
                onValueChange = { onTextFieldChanged(it, RegisterTextFieldType.LAST_NAME) },
                label = stringResource(AuthR.string.auth_label_last_name),
                placeholder = stringResource(AuthR.string.auth_placeholder_last_name),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                isError = lastName.isError,
                errorMessage = lastName.error?.asString(),
                nextFocus = {
                    focusManager.moveFocus(FocusDirection.Next)
                }
            )
            Column {
                // Label Header
                val labelColor =
                    if (genderError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                Text(
                    text = stringResource(AuthR.string.auth_label_gender),
                    style = MaterialTheme.typography.titleSmall,
                    color = labelColor
                )

                // Looping Enum Gender untuk membuat RadioButton berjajar menyamping
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Gender.entries.forEach { genderOption ->
                        SerakarsaRadioButton(
                            text = if (genderOption == Gender.MALE) "Laki-laki" else "Perempuan",
                            selected = gender == genderOption,
                            onClick = { onGenderChanged(genderOption) }
                        )
                    }
                }
            }
            SerakarsaTextField(
                value = birthDayText,
                onValueChange = {},
                label = stringResource(AuthR.string.auth_label_birthday),
                placeholder = stringResource(AuthR.string.auth_placeholder_birthday),
                isError = birthdayError != null,
                errorMessage = birthdayError?.asString(),
                trailingIcon = {
                    Icon(
                        imageVector = event,
                        contentDescription = stringResource(CoreR.string.core_cd_icon_event),
                        tint = MaterialTheme.colorScheme.outline
                    )
                },

                clickable = true,
                singleLine = true,
                onClick = { showDatePicker = true },
                readOnly = true,
                nextFocus = {
                    focusManager.moveFocus(FocusDirection.Next)
                }
            )
            SerakarsaTextField(
                value = address.value,
                onValueChange = { onTextFieldChanged(it, RegisterTextFieldType.ADDRESS) },
                label = stringResource(AuthR.string.auth_label_address),
                placeholder = stringResource(AuthR.string.auth_placeholder_address),
                isError = address.isError,
                errorMessage = address.error?.asString(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                nextFocus = {
                    focusManager.moveFocus(FocusDirection.Next)
                },
            )
            SerakarsaTextField(
                value = email.value,
                onValueChange = { onTextFieldChanged(it, RegisterTextFieldType.EMAIL) },
                label = stringResource(AuthR.string.auth_label_email),
                placeholder = stringResource(AuthR.string.auth_placeholder_email),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                isError = email.isError,
                errorMessage = email.error?.asString(),
                nextFocus = {
                    focusManager.moveFocus(FocusDirection.Next)
                }
            )
            SerakarsaTextField(
                value = password.value,
                onValueChange = { onTextFieldChanged(it, RegisterTextFieldType.PASSWORD) },
                label = stringResource(AuthR.string.auth_label_password),
                placeholder = stringResource(AuthR.string.auth_placeholder_password),
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                trailingIcon = {
                    IconButton(
                        onClick = { isPasswordVisible = !isPasswordVisible }
                    ) {
                        Icon(
                            imageVector = if (isPasswordVisible) visibility else visibility_off,
                            contentDescription = stringResource(CoreR.string.core_cd_toggle_password_visibility),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                isError = password.isError,
                errorMessage = password.error?.asString(),
                nextFocus = {
                    focusManager.moveFocus(FocusDirection.Down)
                }
            )
            SerakarsaTextField(
                value = verifyPassword.value,
                onValueChange = { onTextFieldChanged(it, RegisterTextFieldType.VERIFY_PASSWORD) },
                label = stringResource(AuthR.string.auth_label_confirm_password),
                placeholder = stringResource(AuthR.string.auth_placeholder_confirm_password),
                visualTransformation = if (isVerifyPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                nextFocus = {
                    focusManager.clearFocus()
                },
                trailingIcon = {
                    IconButton(
                        onClick = { isVerifyPasswordVisible = !isVerifyPasswordVisible }
                    ) {
                        Icon(
                            imageVector = if (isVerifyPasswordVisible) visibility else visibility_off,
                            contentDescription = stringResource(CoreR.string.core_cd_toggle_password_visibility),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                isError = verifyPassword.isError,
                errorMessage = verifyPassword.error?.asString(),
            )
        }
        Spacer(Modifier.height(Dimensions.contentPadding))
        SerakarsaFilledButton(
            onClick = {
                onRegisterClicked()
            },
            text = stringResource(AuthR.string.auth_register_btn_sign_up),
            isLoading = isLoading,
        )
        Spacer(Modifier.height(Dimensions.contentPadding))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(stringResource(AuthR.string.auth_register_prompt_have_account))
            Spacer(Modifier.height(4.dp))
            SerakarsaClickableText(
                stringResource(AuthR.string.auth_link_log_in),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                onClick = onNavigateBack
            )
        }


        if (showDatePicker) SerakarsaDatePicker(
            onDateSelected = { selectedDate -> onBirthdayChanged(selectedDate) },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RegisterContentPreview() {
    SerakarsaTheme {
        Scaffold(
            topBar = {
                RegisterAppBar(
                    onNavigateBack = { }
                )
            }
        ) { innerPadding ->
            RegisterUiState().RegisterContent(
                modifier = Modifier.padding(innerPadding),
                onNavigateBack = { }
            )
        }
    }
}
