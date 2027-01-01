package com.teknohole.serakarsa.feature.account.presentation.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.teknohole.serakarsa.core.common.domain.Gender
import com.teknohole.serakarsa.core.designsystem.R as CoreR
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaAsyncContent
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBackButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaCard
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaDatePicker
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaFieldSkeleton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaFilledButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaRadioButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBar
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBarVisuals
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaTextField
import com.teknohole.serakarsa.core.designsystem.components.SnackBarType
import com.teknohole.serakarsa.core.designsystem.icons.event
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.core.designsystem.theme.cardTitle
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.feature.account.R
import com.teknohole.serakarsa.feature.account.presentation.account.components.AccountAvatar
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AccountEditProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: AccountEditProfileViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                AccountEditProfileUiEvent.Saved -> onNavigateBack()
                is AccountEditProfileUiEvent.ShowMessage -> snackBarHostState.showSnackbar(
                    SerakarsaSnackBarVisuals(
                        message = event.message.asString(context),
                        type = SnackBarType.ERROR
                    )
                )
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            AccountEditProfileTopBar(onNavigateBack = onNavigateBack)
        },
        snackbarHost = {
            SnackbarHost(hostState = snackBarHostState) { snackBarData ->
                SerakarsaSnackBar(snackBarData)
            }
        }
    ) { innerPadding ->
        SerakarsaAsyncContent(
            isLoading = state.isLoadingProfile,
            loading = {
                SerakarsaFieldSkeleton(
                    modifier = Modifier.padding(innerPadding).padding(16.dp),
                    count = 6
                )
            }
        ) {
            AccountEditProfileContent(
                state = state,
                modifier = Modifier.padding(innerPadding),
                onFieldChanged = viewModel::onFieldChanged,
                onGenderChanged = viewModel::onGenderChanged,
                onBirthdayChanged = viewModel::onBirthdayChanged,
                onSaveClicked = viewModel::onSaveClicked
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountEditProfileTopBar(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.account_edit_profile_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        navigationIcon = {
            SerakarsaBackButton(onNavigateBack = onNavigateBack)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = modifier.shadow(
            elevation = 2.dp,
            spotColor = Color.Black,
            ambientColor = Color.White
        )
    )
}

@Composable
fun AccountEditProfileContent(
    state: AccountEditProfileUiState,
    modifier: Modifier = Modifier,
    onFieldChanged: (String, AccountEditProfileFieldType) -> Unit = { _, _ -> },
    onGenderChanged: (Gender) -> Unit = {},
    onBirthdayChanged: (java.util.Date) -> Unit = {},
    onSaveClicked: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")) }
    val birthdayText = state.birthday.value?.let { dateFormat.format(it) }.orEmpty()
    val fullName = listOf(state.firstName.value, state.lastName.value)
        .filter { it.isNotBlank() }
        .joinToString(" ")
        .ifBlank { "User" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SerakarsaCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimensions.cardGap)
            ) {
                AccountAvatar(
                    fullName = fullName,
                    profilePicture = state.profilePicture,
                    size = 56.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Dimensions.smallGap)
                ) {
                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.cardTitle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.account_edit_profile_subtitle_instruction),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        SerakarsaTextField(
            value = state.firstName.value,
            onValueChange = {
                onFieldChanged(it, AccountEditProfileFieldType.FIRST_NAME)
            },
            label = stringResource(R.string.account_label_first_name),
            placeholder = stringResource(R.string.account_placeholder_first_name),
            isError = state.firstName.shouldShowError,
            errorMessage = state.firstName.error?.asString(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            nextFocus = { focusManager.moveFocus(FocusDirection.Next) }
        )
        SerakarsaTextField(
            value = state.lastName.value,
            onValueChange = {
                onFieldChanged(it, AccountEditProfileFieldType.LAST_NAME)
            },
            label = stringResource(R.string.account_label_last_name),
            placeholder = stringResource(R.string.account_placeholder_last_name),
            isError = state.lastName.shouldShowError,
            errorMessage = state.lastName.error?.asString(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            nextFocus = { focusManager.moveFocus(FocusDirection.Next) }
        )
        SerakarsaTextField(
            value = state.email.value,
            onValueChange = {
                onFieldChanged(it, AccountEditProfileFieldType.EMAIL)
            },
            label = stringResource(R.string.account_label_email),
            placeholder = stringResource(R.string.account_placeholder_email),
            isError = state.email.shouldShowError,
            errorMessage = state.email.error?.asString(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            nextFocus = { focusManager.moveFocus(FocusDirection.Next) }
        )
        SerakarsaTextField(
            value = state.phoneNumber.value,
            onValueChange = {
                onFieldChanged(it, AccountEditProfileFieldType.PHONE_NUMBER)
            },
            label = stringResource(R.string.account_label_phone_number),
            placeholder = stringResource(R.string.account_placeholder_phone_number),
            isError = state.phoneNumber.shouldShowError,
            errorMessage = state.phoneNumber.error?.asString(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),
            nextFocus = { focusManager.moveFocus(FocusDirection.Next) }
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.account_label_gender),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Gender.entries.forEach { genderOption ->
                    SerakarsaRadioButton(
                        text = stringResource(
                            when (genderOption) {
                                Gender.MALE -> R.string.account_gender_male
                                Gender.FEMALE -> R.string.account_gender_female
                            }
                        ),
                        selected = state.gender == genderOption,
                        onClick = { onGenderChanged(genderOption) }
                    )
                }
            }
        }

        SerakarsaTextField(
            value = birthdayText,
            onValueChange = {},
            label = stringResource(R.string.account_label_birthday),
            placeholder = stringResource(R.string.account_placeholder_birthday),
            isError = state.birthday.shouldShowError,
            errorMessage = state.birthday.error?.asString(),
            trailingIcon = {
                Icon(
                    imageVector = event,
                    contentDescription = stringResource(CoreR.string.core_cd_icon_event),
                    tint = MaterialTheme.colorScheme.outline
                )
            },
            readOnly = true,
            clickable = true,
            onClick = { showDatePicker = true }
        )

        SerakarsaTextField(
            value = state.address.value,
            onValueChange = {
                onFieldChanged(it, AccountEditProfileFieldType.ADDRESS)
            },
            label = stringResource(R.string.account_label_address),
            placeholder = stringResource(R.string.account_placeholder_address),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            singleLine = false,
            minLine = 3,
            maxLine = 5,
            nextFocus = { focusManager.clearFocus() }
        )

        Spacer(Modifier.height(4.dp))
        SerakarsaFilledButton(
            onClick = onSaveClicked,
            text = stringResource(R.string.account_btn_save_changes),
            isLoading = state.isSaving
        )
        Spacer(Modifier.height(16.dp))

        if (showDatePicker) {
            SerakarsaDatePicker(
                onDateSelected = { onBirthdayChanged(it) },
                onDismiss = { showDatePicker = false }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AccountEditProfileScreenPreview() {
    SerakarsaTheme {
        Scaffold(
            topBar = { AccountEditProfileTopBar(onNavigateBack = {}) }
        ) { innerPadding ->
            AccountEditProfileContent(
                state = AccountEditProfileUiState(
                    firstName = com.teknohole.serakarsa.core.common.state.FormField("Farhan"),
                    lastName = com.teknohole.serakarsa.core.common.state.FormField("Pratama"),
                    email = com.teknohole.serakarsa.core.common.state.FormField("farhan@teknohole.id"),
                    phoneNumber = com.teknohole.serakarsa.core.common.state.FormField("+628123456789"),
                    address = com.teknohole.serakarsa.core.common.state.FormField("Bandung"),
                    birthday = com.teknohole.serakarsa.core.common.state.FormField(java.util.Date()),
                    isLoadingProfile = false
                ),
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
