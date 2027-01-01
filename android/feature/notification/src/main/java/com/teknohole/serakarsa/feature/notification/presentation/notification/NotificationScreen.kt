package com.teknohole.serakarsa.feature.notification.presentation.notification

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaAsyncContent
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaBackButton
import com.teknohole.serakarsa.core.designsystem.components.SerakarsaSnackBar
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsMoreVert
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsNotifications
import com.teknohole.serakarsa.core.designsystem.icons.cards_star
import com.teknohole.serakarsa.core.designsystem.icons.person
import com.teknohole.serakarsa.core.designsystem.theme.Dimensions
import com.teknohole.serakarsa.core.designsystem.theme.IconRole
import com.teknohole.serakarsa.core.designsystem.theme.iconColors
import com.teknohole.serakarsa.core.designsystem.utils.asString
import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import com.teknohole.serakarsa.feature.notification.R
import com.teknohole.serakarsa.feature.notification.presentation.notification.components.NotificationDeleteAllDialog
import com.teknohole.serakarsa.feature.notification.presentation.notification.components.NotificationEmptyState
import com.teknohole.serakarsa.feature.notification.presentation.notification.components.NotificationItem
import com.teknohole.serakarsa.feature.notification.presentation.notification.components.NotificationPermissionBanner
import com.teknohole.serakarsa.feature.notification.presentation.notification.components.NotificationSkeleton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    modifier: Modifier = Modifier,
    viewModel: NotificationViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    showPermissionBanner: Boolean = false,
    onOpenAppNotificationSettings: () -> Unit = {},
    onOpenDeepLink: (String) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(showPermissionBanner) {
        viewModel.onPermissionBannerVisibilityChanged(showPermissionBanner)
    }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is NotificationUiEvent.ShowMessage ->
                    snackbarHostState.showSnackbar(event.message.asString(context))

                is NotificationUiEvent.OpenDeepLink -> onOpenDeepLink(event.screen)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Text(
                        text = stringResource(R.string.notification_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = { SerakarsaBackButton(onNavigateBack = onNavigateBack) },
                actions = {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = MaterialSymbolsMoreVert,
                            contentDescription = stringResource(R.string.notification_menu_more)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.notification_menu_mark_all_read)) },
                            onClick = {
                                menuExpanded = false
                                viewModel.onMarkAllReadClicked()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.notification_menu_delete_all)) },
                            onClick = {
                                menuExpanded = false
                                viewModel.onDeleteAllClicked()
                            }
                        )
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data -> SerakarsaSnackBar(data) }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            if (state.showPermissionBanner) {
                NotificationPermissionBanner(onOpenSettings = onOpenAppNotificationSettings)
            }

            NotificationFilterRow(
                selected = state.filter,
                onSelected = viewModel::onFilterSelected
            )

            SerakarsaAsyncContent(
                isLoading = state.isLoading && state.groups.isEmpty(),
                loading = { NotificationSkeleton() }
            ) {
                if (state.isEmpty) {
                    NotificationEmptyState(filter = state.filter)
                } else {
                    NotificationList(
                        groups = state.groups,
                        onItemClicked = viewModel::onItemClicked,
                        onDeleteClicked = viewModel::onDeleteClicked,
                        onExitFinished = viewModel::onExitFinished
                    )
                }
            }
        }
    }

    if (state.showDeleteAllDialog) {
        NotificationDeleteAllDialog(
            onConfirm = viewModel::onDeleteAllConfirmed,
            onDismiss = viewModel::onDeleteAllDismissed
        )
    }
}

@Composable
private fun NotificationFilterRow(
    selected: NotificationFilter,
    onSelected: (NotificationFilter) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimensions.contentPadding, vertical = Dimensions.itemGap),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(NotificationFilter.entries) { filter ->
            val isSelected = filter == selected
            SuggestionChip(
                onClick = { onSelected(filter) },
                label = {
                    Text(
                        text = stringResource(filter.labelRes()),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.iconColors(IconRole.Action).background
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    labelColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            )
        }
    }
}

@Composable
private fun NotificationList(
    groups: List<NotificationGroupUiModel>,
    onItemClicked: (com.teknohole.serakarsa.core.domain.model.notification.AppNotification) -> Unit,
    onDeleteClicked: (com.teknohole.serakarsa.core.domain.model.notification.AppNotification) -> Unit,
    onExitFinished: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Dimensions.contentPadding, vertical = Dimensions.itemGap),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        groups.forEach { group ->
            item(key = "header-${group.label}") {
                NotificationExit(visible = group.items.any { !it.isExiting }) {
                    Text(
                        text = group.label.asString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }
            }
            items(
                items = group.items,
                key = { item -> item.notification.id }
            ) { item ->
                NotificationExit(
                    visible = !item.isExiting,
                    onFinished = { onExitFinished(item.notification.id) }
                ) {
                    NotificationItem(
                        item = item,
                        onOpen = { onItemClicked(item.notification) },
                        onDelete = { onDeleteClicked(item.notification) }
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

internal fun NotificationFilter.labelRes(): Int = when (this) {
    NotificationFilter.ALL -> R.string.notification_filter_all
    NotificationFilter.PERSONAL -> R.string.notification_filter_personal
    NotificationFilter.PROMO -> R.string.notification_filter_promo
    NotificationFilter.SYSTEM -> R.string.notification_filter_system
}

internal fun NotificationCategory.icon(): ImageVector = when (this) {
    NotificationCategory.PERSONAL -> person
    NotificationCategory.PROMO -> cards_star
    NotificationCategory.SYSTEM -> MaterialSymbolsNotifications
}

internal fun NotificationCategory.contentDescriptionRes(): Int = when (this) {
    NotificationCategory.PERSONAL -> R.string.notification_cd_category_personal
    NotificationCategory.PROMO -> R.string.notification_cd_category_promo
    NotificationCategory.SYSTEM -> R.string.notification_cd_category_system
}
