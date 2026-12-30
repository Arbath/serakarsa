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
import com.teknohole.core.domain.model.notification.NotificationDeepLink
import com.teknohole.core.navigation.AccountEditProfileRoute
import com.teknohole.core.navigation.AiChatRoute
import com.teknohole.core.navigation.DELETED_DEVICE_ID
import com.teknohole.core.navigation.HomeRoute
import com.teknohole.core.navigation.IotDeviceRoute
import com.teknohole.core.navigation.IotScheduleDeviceRelayFormRoute
import com.teknohole.core.navigation.IotServiceRoute
import com.teknohole.core.navigation.KEY_SCHEDULE_CHANGED
import com.teknohole.core.navigation.LoginRoute
import com.teknohole.core.navigation.NotificationRoute
import com.teknohole.core.navigation.RegisterOtpRoute
import com.teknohole.core.navigation.RegisterRoute
import com.teknohole.core.navigation.RequestPassOtpRoute
import com.teknohole.core.navigation.ResetPassDoneRoute
import com.teknohole.core.navigation.ResetPasswordGraph
import com.teknohole.core.navigation.SetNewPassOtpRoute
import com.teknohole.core.navigation.SplashRoute
import com.teknohole.core.navigation.VerifyPassOtpRoute
import com.teknohole.feature.account.presentation.account.AccountEditProfileScreen
import com.teknohole.feature.aichat.presentation.aichat.AiChatScreen
import com.teknohole.feature.auth.presentation.login.LoginScreen
import com.teknohole.feature.auth.presentation.register.RegisterOtpScreen
import com.teknohole.feature.auth.presentation.register.RegisterScreen
import com.teknohole.feature.auth.presentation.register.RegisterViewModel
import com.teknohole.feature.auth.presentation.resetpass.RequestPassOtpScreen
import com.teknohole.feature.auth.presentation.resetpass.ResetPassDoneScreen
import com.teknohole.feature.auth.presentation.resetpass.ResetPassViewModel
import com.teknohole.feature.auth.presentation.resetpass.SetNewPassScreen
import com.teknohole.feature.auth.presentation.resetpass.VerifyPassOtpScreen
import com.teknohole.feature.auth.presentation.splash.SplashScreen
import com.teknohole.feature.iot.presentation.dashboard.IotDashboardScreen
import com.teknohole.feature.iot.presentation.dashboard.IotDashboardViewModel
import com.teknohole.feature.iot.presentation.device.IotDeviceDetailScreen
import com.teknohole.feature.iot.presentation.device.IotDeviceDetailViewModel
import com.teknohole.feature.iot.presentation.schedule.IotRelayScheduleFormScreen
import com.teknohole.feature.notification.presentation.notification.NotificationScreen
import com.teknohole.serakarsa.notification.NotificationPermissionGate
import com.teknohole.serakarsa.notification.areNotificationsEnabled
import com.teknohole.serakarsa.notification.openAppNotificationSettings
import com.teknohole.serakarsa.ui.dashboard.MainDashboardScreen
import kotlinx.coroutines.flow.StateFlow

@Composable
fun AppNavHost(
    notificationOpenRequest: StateFlow<NotificationOpenRequest?>? = null,
    onNotificationOpenHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val unreadNotificationCount = rememberUnreadNotificationCount()
    val currentDeviceId = rememberRegisteredDeviceId()
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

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
        navController = navController, startDestination = SplashRoute,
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
        composable<SplashRoute> {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(HomeRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(LoginRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                }
            )
        }

        composable<LoginRoute> {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(HomeRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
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

        composable<RegisterOtpRoute> { backStackEntry ->
            val args = backStackEntry.toRoute<RegisterOtpRoute>()

            RegisterOtpScreen(
                email = args.email,
                onNavigateBack = { navController.popBackStack() },
                onNavigateHome = {
                    navController.navigate(HomeRoute) {
                        popUpTo<LoginRoute> { inclusive = true }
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
                        stringResource(com.teknohole.feature.auth.R.string.auth_link_back_to_account)
                    } else {
                        null
                    },
                    title = if (graphArgs.fromAccount) {
                        stringResource(com.teknohole.feature.auth.R.string.auth_reset_pass_title_for_account)
                    } else {
                        null
                    },
                    subtitle = if (graphArgs.fromAccount) {
                        stringResource(com.teknohole.feature.auth.R.string.auth_reset_pass_subtitle_for_account)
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
                        stringResource(com.teknohole.feature.auth.R.string.auth_link_back_to_account)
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
                        stringResource(com.teknohole.feature.auth.R.string.auth_link_back_to_account)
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

        composable<HomeRoute> {
            NotificationPermissionGate(onRequestPermission = {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            })
            val unreadCount by unreadNotificationCount

            MainDashboardScreen(
                unreadNotificationCount = unreadCount,
                currentDeviceId = currentDeviceId,
                onNavigateToAiChat = { userId ->
                    navController.navigate(AiChatRoute(userId))
                },
                onNavigateToIot = {
                    navController.navigate(IotServiceRoute)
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

        composable<IotServiceRoute> { backStackEntry ->
            val viewModel: IotDashboardViewModel = hiltViewModel(backStackEntry)

            val deletedDeviceFlow = remember(backStackEntry) {
                backStackEntry.savedStateHandle.getStateFlow<String?>(DELETED_DEVICE_ID, null)
            }

            LaunchedEffect(backStackEntry, deletedDeviceFlow) {
                deletedDeviceFlow.collect { deletedDeviceId ->
                    if (deletedDeviceId != null) {
                        backStackEntry.savedStateHandle[DELETED_DEVICE_ID] = null
                        viewModel.onDeviceDeleted(deletedDeviceId)
                    }
                }
            }

            viewModel.IotDashboardScreen(
                onNavigateToDetail = { deviceId ->
                    navController.navigate(IotDeviceRoute(deviceId))
                }
            ) { navController.popBackStack() }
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
                    val dashboardEntry = navController.getBackStackEntry<IotServiceRoute>()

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
