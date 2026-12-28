package com.transneft.app.app

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.transneft.app.feature.auth.presentation.AuthMode
import com.transneft.app.feature.auth.presentation.AuthScreen
import com.transneft.app.feature.auth.presentation.AuthViewModel
import com.transneft.app.feature.activity.presentation.ActivityDetailsScreen
import com.transneft.app.feature.home.presentation.HomeScreen
import com.transneft.app.feature.home.presentation.HomeViewModel
import com.transneft.app.feature.news.presentation.NewsDetailsScreen
import com.transneft.app.feature.splash.presentation.SplashRoute

@Composable
fun TransneftApp(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val appViewModel: TransneftAppViewModel = hiltViewModel()
    val homeViewModel: HomeViewModel = hiltViewModel()
    val isAuthorized by appViewModel.isAuthorized.collectAsState()
    val profileContentUiState by homeViewModel.uiState.collectAsState()

    LaunchedEffect(isAuthorized, profileContentUiState.hasAttemptedInitialLoad, profileContentUiState.isLoading) {
        if (isAuthorized && !profileContentUiState.hasAttemptedInitialLoad && !profileContentUiState.isLoading) {
            homeViewModel.refresh()
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppDestination.Splash.route,
        modifier = modifier,
        enterTransition = {
            when (targetState.destination.route) {
                AppDestination.Home.route -> slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = AppMotion.verticalTransitionSpec
                )

                AppDestination.NewsDetails.route -> slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = AppMotion.horizontalTransitionSpec
                )

                AppDestination.ActivityDetails.route -> slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = AppMotion.horizontalTransitionSpec
                )

                else -> EnterTransition.None
            }
        },
        exitTransition = {
            when (targetState.destination.route) {
                AppDestination.Home.route -> slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = AppMotion.verticalTransitionSpec
                )

                AppDestination.NewsDetails.route -> slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = AppMotion.horizontalTransitionSpec
                )

                AppDestination.ActivityDetails.route -> slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = AppMotion.horizontalTransitionSpec
                )

                else -> ExitTransition.None
            }
        },
        popEnterTransition = {
            when (initialState.destination.route) {
                AppDestination.NewsDetails.route -> slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = AppMotion.horizontalTransitionSpec
                )

                AppDestination.ActivityDetails.route -> slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = AppMotion.horizontalTransitionSpec
                )

                else -> EnterTransition.None
            }
        },
        popExitTransition = {
            when (initialState.destination.route) {
                AppDestination.NewsDetails.route -> slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = AppMotion.horizontalTransitionSpec
                )

                AppDestination.ActivityDetails.route -> slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = AppMotion.horizontalTransitionSpec
                )

                else -> ExitTransition.None
            }
        }
    ) {
        composable(route = AppDestination.Splash.route) {
            SplashRoute(
                shouldWaitForProfileContent = true,
                isProfileContentReady = profileContentUiState.hasAttemptedInitialLoad && !profileContentUiState.isLoading,
                onSplashFinished = {
                    navController.navigate(AppDestination.Home.route) {
                        popUpTo(AppDestination.Splash.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = AppDestination.Home.route) {
            HomeScreen(
                isAuthorized = isAuthorized,
                profileContentUiState = profileContentUiState,
                onRetryProfileContent = homeViewModel::refresh,
                onSubmitAppeal = homeViewModel::submitAppeal,
                onDismissAppealMessage = homeViewModel::clearAppealSubmissionMessage,
                onLogout = appViewModel::logout,
                onOpenLogin = {
                    navController.navigate(AppDestination.Login.route) {
                        launchSingleTop = true
                    }
                },
                onOpenRegister = {
                    navController.navigate(AppDestination.Register.route) {
                        launchSingleTop = true
                    }
                },
                onOpenNews = { newsId ->
                    val currentEntry = navController.currentBackStackEntry
                    val canNavigate = currentEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED

                    if (canNavigate) {
                        navController.navigate(AppDestination.NewsDetails.createRoute(newsId)) {
                            launchSingleTop = true
                        }
                    }
                },
                onOpenActivity = { activityId ->
                    val currentEntry = navController.currentBackStackEntry
                    val canNavigate = currentEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED

                    if (canNavigate) {
                        navController.navigate(AppDestination.ActivityDetails.createRoute(activityId)) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(route = AppDestination.Login.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()

            AuthScreen(
                mode = AuthMode.Login,
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onLoginSubmit = viewModel::login,
                onRegisterSubmit = { _, _, _, _ -> },
                onPrepareRegistration = { },
                onRefreshRegistrationCaptcha = { },
                onVerifyRegistrationCode = { },
                onResendRegistrationCode = { },
                onReturnToRegistrationForm = { },
                onAuthSuccess = {
                    homeViewModel.refresh()
                },
                onSuccessHandled = viewModel::consumeSuccess
            )
        }

        composable(route = AppDestination.Register.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()

            AuthScreen(
                mode = AuthMode.Register,
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onLoginSubmit = { _, _ -> },
                onRegisterSubmit = viewModel::register,
                onPrepareRegistration = viewModel::prepareRegistration,
                onRefreshRegistrationCaptcha = viewModel::refreshRegistrationCaptcha,
                onVerifyRegistrationCode = viewModel::verifyRegistrationCode,
                onResendRegistrationCode = viewModel::resendRegistrationCode,
                onReturnToRegistrationForm = viewModel::returnToRegistrationForm,
                onAuthSuccess = {
                    homeViewModel.refresh()
                },
                onSuccessHandled = viewModel::consumeSuccess
            )
        }

        composable(
            route = AppDestination.NewsDetails.route,
            arguments = listOf(
                navArgument(AppDestination.NewsDetails.ARG_NEWS_ID) {
                    type = NavType.StringType
                }
            )
        ) {
            NewsDetailsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = AppDestination.ActivityDetails.route,
            arguments = listOf(
                navArgument(AppDestination.ActivityDetails.ARG_ACTIVITY_ID) {
                    type = NavType.StringType
                }
            )
        ) {
            ActivityDetailsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

private object AppMotion {
    val verticalTransitionSpec = tween<IntOffset>(
        durationMillis = 700,
        easing = androidx.compose.animation.core.FastOutSlowInEasing
    )
    val horizontalTransitionSpec = tween<IntOffset>(
        durationMillis = 420,
        easing = androidx.compose.animation.core.FastOutSlowInEasing
    )
}
