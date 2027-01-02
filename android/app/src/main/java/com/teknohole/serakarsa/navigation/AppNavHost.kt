package com.teknohole.serakarsa.navigation

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.teknohole.serakarsa.core.domain.model.notification.NotificationDeepLink
import com.teknohole.serakarsa.core.navigation.AccountEditProfileRoute
import com.teknohole.serakarsa.core.navigation.AiChatRoute
import com.teknohole.serakarsa.core.navigation.DELETED_DEVICE_ID
import com.teknohole.serakarsa.core.navigation.HomeRoute
import com.teknohole.serakarsa.core.navigation.IotDeviceRoute
import com.teknohole.serakarsa.core.navigation.IotScheduleDeviceRelayFormRoute
import com.teknohole.serakarsa.core.navigation.KEY_SCHEDULE_CHANGED
import com.teknohole.serakarsa.core.navigation.LoginRoute
import com.teknohole.serakarsa.core.navigation.NotificationRoute
import com.teknohole.serakarsa.core.navigation.RegisterOtpRoute
import com.teknohole.serakarsa.core.navigation.RegisterRoute
import com.teknohole.serakarsa.core.navigation.RequestPassOtpRoute
import com.teknohole.serakarsa.core.navigation.ResetPassDoneRoute
import com.teknohole.serakarsa.core.navigation.ResetPasswordGraph
import com.teknohole.serakarsa.core.navigation.SetNewPassOtpRoute
import com.teknohole.serakarsa.core.navigation.VerifyPassOtpRoute
import com.teknohole.serakarsa.feature.account.presentation.account.AccountEditProfileScreen
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.AiChatScreen
import com.teknohole.serakarsa.feature.auth.presentation.login.LoginScreen
import com.teknohole.serakarsa.feature.auth.presentation.register.RegisterOtpScreen
import com.teknohole.serakarsa.feature.auth.presentation.register.RegisterOtpViewModel
import com.teknohole.serakarsa.feature.auth.presentation.register.RegisterScreen
import com.teknohole.serakarsa.feature.auth.presentation.register.RegisterViewModel
import com.teknohole.serakarsa.feature.auth.presentation.resetpass.RequestPassOtpScreen
import com.teknohole.serakarsa.feature.auth.presentation.resetpass.ResetPassDoneScreen
import com.teknohole.serakarsa.feature.auth.presentation.resetpass.ResetPassViewModel
import com.teknohole.serakarsa.feature.auth.presentation.resetpass.SetNewPassScreen
import com.teknohole.serakarsa.feature.auth.presentation.resetpass.VerifyPassOtpScreen
import com.teknohole.serakarsa.feature.iot.presentation.dashboard.IotDashboardViewModel
import com.teknohole.serakarsa.feature.iot.presentation.device.IotDeviceDetailScreen
import com.teknohole.serakarsa.feature.iot.presentation.device.IotDeviceDetailViewModel
import com.teknohole.serakarsa.feature.iot.presentation.schedule.IotRelayScheduleFormScreen
import com.teknohole.serakarsa.feature.notification.presentation.notification.NotificationScreen
import com.teknohole.serakarsa.notification.NotificationPermissionGate
import com.teknohole.serakarsa.notification.areNotificationsEnabled
import com.teknohole.serakarsa.notification.openAppNotificationSettings
import com.teknohole.serakarsa.ui.dashboard.MainDashboardScreen
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.Flow
import com.teknohole.serakarsa.core.datastore.AuthSession

@Composable
fun AppNavHost(
    startAtHome: Boolean,
    session: Flow<AuthSession>,
    notificationOpenRequest: StateFlow<NotificationOpenRequest?>? = null,
    onNotificationOpenHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val unreadNotificationCount = rememberUnreadNotificationCount()
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(session) {
        session.collect { state ->
            if (!state.acceptsPush) onNotificationOpenHandled()
            if (state.expired && runCatching { navController.getBackStackEntry<HomeRoute>() }.isSuccess) {
                navController.navigate(LoginRoute) {
                    popUpTo(HomeRoute) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    if (notificationOpenRequest != null) {
        LaunchedEffect(Unit) {
            notificationOpenRequest.collect { request ->
                if (request != null) {
                    navController.navigate(NotificationRoute)
                    onNotificationOpenHandled()
                }
            }
        }
    }

    fun isLoginInBackStack(): Boolean = runCatching {
        navController.getBackStackEntry<LoginRoute>()
    }.isSuccess

    fun navigateBackFromResetFlow() {
        if (isLoginInBackStack()) {
            navController.popBackStack<LoginRoute>(inclusive = false)
        } else {
            // Alur reset dibuka dari halaman Akun.
            navController.popBackStack<HomeRoute>(inclusive = false)
        }
    }

    fun navigateToLoginAfterReset() {
        if (isLoginInBackStack()) {
            navController.popBackStack<LoginRoute>(inclusive = false)
        } else {
            navController.navigate(LoginRoute) {
                popUpTo(HomeRoute) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (startAtHome) HomeRoute else LoginRoute,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                )
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                )
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                )
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                )
            )
        },
        predictivePopEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                )
            )
        },
        predictivePopExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                )
            )
        }
    ) {
        composable<LoginRoute> {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(HomeRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                },
                onNavigateToRegisterOtp = { email, registrationId ->
                    navController.navigate(RegisterOtpRoute(email = email, registrationId = registrationId)) {
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(RegisterRoute)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(ResetPasswordGraph())
                }
            )
        }



        composable<RegisterRoute> {
            val viewModel: RegisterViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            viewModel.RegisterScreen(
                onNavigateBack = { navController.popBackStack() }
            ) {
                navController.navigate(
                    RegisterOtpRoute(
                        email = uiState.email.value,
                        registrationId = uiState.registrationId ?: ""
                    )
                )
            }
        }

        composable<RegisterOtpRoute> {

            val viewModel: RegisterOtpViewModel = hiltViewModel()

            viewModel.RegisterOtpScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateHome = {
                    navController.navigate(HomeRoute) {
                        popUpTo<LoginRoute> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        navigation<ResetPasswordGraph>(
            startDestination = RequestPassOtpRoute
        ) {
            composable<RequestPassOtpRoute> { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry<ResetPasswordGraph>()
                }
                val graphArgs = remember(backStackEntry) {
                    parentEntry.toRoute<ResetPasswordGraph>()
                }

                val sharedViewModel: ResetPassViewModel = hiltViewModel(parentEntry)
                LaunchedEffect(graphArgs.email) {
                    sharedViewModel.prefillEmail(graphArgs.email)
                }
                RequestPassOtpScreen(
                    viewModel = sharedViewModel,
                    onNavigateLogin = {
                        navigateBackFromResetFlow()
                    },
                    onNavigateToVerifyPasOtp = {
                        navController.navigate(VerifyPassOtpRoute)
                    },
                    backLabel = if (graphArgs.fromAccount) {
                        stringResource(com.teknohole.serakarsa.feature.auth.R.string.auth_link_back_to_account)
                    } else {
                        null
                    },
                    title = if (graphArgs.fromAccount) {
                        stringResource(com.teknohole.serakarsa.feature.auth.R.string.auth_reset_pass_title_for_account)
                    } else {
                        null
                    },
                    subtitle = if (graphArgs.fromAccount) {
                        stringResource(com.teknohole.serakarsa.feature.auth.R.string.auth_reset_pass_subtitle_for_account)
                    } else {
                        null
                    }
                )

            }

            composable<VerifyPassOtpRoute> { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry<ResetPasswordGraph>()
                }
                val graphArgs = remember(backStackEntry) {
                    parentEntry.toRoute<ResetPasswordGraph>()
                }

                val sharedViewModel: ResetPassViewModel = hiltViewModel(parentEntry)
                VerifyPassOtpScreen(
                    viewModel = sharedViewModel,
                    onNavigateLogin = {
                        navigateBackFromResetFlow()
                    },
                    onNavigateToSetNewPass = {
                        navController.navigate(SetNewPassOtpRoute)
                    },
                    backLabel = if (graphArgs.fromAccount) {
                        stringResource(com.teknohole.serakarsa.feature.auth.R.string.auth_link_back_to_account)
                    } else {
                        null
                    }
                )
            }

            composable<SetNewPassOtpRoute> { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry<ResetPasswordGraph>()
                }
                val graphArgs = remember(backStackEntry) {
                    parentEntry.toRoute<ResetPasswordGraph>()
                }

                val sharedViewModel: ResetPassViewModel = hiltViewModel(parentEntry)
                SetNewPassScreen(
                    viewModel = sharedViewModel,
                    onNavigateLogin = { navigateBackFromResetFlow() },
                    onNavigateToResetPassDone = {
                        navController.navigate(ResetPassDoneRoute)
                    },
                    backLabel = if (graphArgs.fromAccount) {
                        stringResource(com.teknohole.serakarsa.feature.auth.R.string.auth_link_back_to_account)
                    } else {
                        null
                    }
                )
            }

            composable<ResetPassDoneRoute> {
                ResetPassDoneScreen(onNavigateLogin = {
                    navigateToLoginAfterReset()
                })
            }
        }

        composable<HomeRoute> { backStackEntry ->
            val devicesViewModel: IotDashboardViewModel = hiltViewModel(backStackEntry)

            val deletedDeviceFlow = remember(backStackEntry) {
                backStackEntry.savedStateHandle.getStateFlow<String?>(DELETED_DEVICE_ID, null)
            }

            LaunchedEffect(backStackEntry, deletedDeviceFlow) {
                deletedDeviceFlow.collect { deletedDeviceId ->
                    if (deletedDeviceId != null) {
                        backStackEntry.savedStateHandle[DELETED_DEVICE_ID] = null
                        devicesViewModel.onDeviceDeleted(deletedDeviceId)
                    }
                }
            }

            NotificationPermissionGate(onRequestPermission = {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            })
            val unreadCount by unreadNotificationCount

            MainDashboardScreen(
                devicesViewModel = devicesViewModel,
                unreadNotificationCount = unreadCount,
                onNavigateToAiChat = {
                    navController.navigate(AiChatRoute)
                },
                onNavigateToDetailIot = { deviceId ->
                    navController.navigate(IotDeviceRoute(deviceId))
                },
                onNavigateToEditProfile = {
                    navController.navigate(AccountEditProfileRoute)
                },
                onNavigateToResetPassword = { email ->
                    navController.navigate(
                        ResetPasswordGraph(email = email, fromAccount = true)
                    )
                },
                onLogout = {
                    navController.navigate(LoginRoute) {
                        popUpTo(HomeRoute) { inclusive = true }
                    }
                },
                onNavigateToNotifications = {
                    navController.navigate(NotificationRoute)
                }
            )
        }

        composable<NotificationRoute> {
            NotificationScreen(
                onNavigateBack = { navController.popBackStack() },
                showPermissionBanner = !context.areNotificationsEnabled(),
                onOpenAppNotificationSettings = { context.openAppNotificationSettings() },
                onOpenDeepLink = { screen ->
                    // Deep link `data.screen`: hanya nilai yang dikenal yang dipakai.
                    when (NotificationDeepLink.fromScreen(screen)) {
                        NotificationDeepLink.PROMO_DETAIL -> Unit
                        NotificationDeepLink.NOTIFICATION -> Unit
                        null -> Unit
                    }
                }
            )
        }

        composable<AccountEditProfileRoute> {
            AccountEditProfileScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }


        composable<AiChatRoute> {
            AiChatScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<IotDeviceRoute> { backStackEntry ->
            val viewModel: IotDeviceDetailViewModel = hiltViewModel(backStackEntry)

            val scheduleChangedFlow = remember(backStackEntry) {
                backStackEntry.savedStateHandle.getStateFlow(
                    KEY_SCHEDULE_CHANGED, false
                )
            }

            LaunchedEffect(scheduleChangedFlow) {
                scheduleChangedFlow.collect { isChanged ->
                    Log.d("ScheduleFlow", "Device Detail received: $isChanged")
                    if (isChanged) {
                        backStackEntry.savedStateHandle[KEY_SCHEDULE_CHANGED] = false
                        viewModel.fetchRelaysSchedules(forceRefresh = true)
                    }
                }
            }
            IotDeviceDetailScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToScheduleForm = { deviceId, scheduleId ->
                    navController.navigate(
                        IotScheduleDeviceRelayFormRoute(
                            deviceId = deviceId,
                            scheduleId = scheduleId
                        )
                    )
                },
                onDeviceDeleted = { deletedDeviceId ->
                    Log.d("DeleteDeviceFlow", "1. Callback received ID: $deletedDeviceId")
                    val dashboardEntry = navController.getBackStackEntry<HomeRoute>()

                    dashboardEntry.savedStateHandle[
                        DELETED_DEVICE_ID
                    ] = deletedDeviceId

                    navController.popBackStack()
                }
            )
        }

        composable<IotScheduleDeviceRelayFormRoute> {
            IotRelayScheduleFormScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onScheduleSaved = {
                    Log.d("ScheduleFlow", "2. onScheduleSaved called")

                    val detailEntry = navController.getBackStackEntry<IotDeviceRoute>()
                    Log.d("ScheduleFlow", "3. Sending result to Device Detail")
                    detailEntry.savedStateHandle[KEY_SCHEDULE_CHANGED] = true
                    Log.d("ScheduleFlow", "4. Result sent")

                    navController.popBackStack()
                }
            )
        }
    }
}
