package com.adt.adtclient

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.google_docs
import adtclient.composeapp.generated.resources.limited_offer
import adtclient.composeapp.generated.resources.money_bag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.components.PillTab
import com.adt.adtclient.core.ui.components.PillTabBar
import com.adt.adtclient.core.ui.theme.MototaxiTheme
import com.adt.adtclient.feature.auth.presentation.login.LoginScreen
import com.adt.adtclient.feature.auth.presentation.login.LoginViewModel
import com.adt.adtclient.feature.auth.presentation.splash.SplashScreen
import com.adt.adtclient.feature.auth.presentation.splash.SplashViewModel
import com.adt.adtclient.feature.documents.presentation.DocumentsScreen
import com.adt.adtclient.feature.documents.presentation.DocumentsViewModel
import com.adt.adtclient.feature.loan.presentation.home.LoanScreen
import com.adt.adtclient.feature.loan.presentation.home.LoanViewModel
import com.adt.adtclient.feature.loan.presentation.upload.UploadDocumentScreen
import com.adt.adtclient.feature.loan.presentation.upload.UploadDocumentViewModel
import com.adt.adtclient.feature.notifications.presentation.NotificationsScreen
import com.adt.adtclient.feature.notifications.presentation.NotificationsViewModel
import com.adt.adtclient.feature.promotions.presentation.PromotionsScreen
import com.adt.adtclient.feature.promotions.presentation.PromotionsViewModel
import com.adt.adtclient.feature.profile.presentation.ProfileScreen
import com.adt.adtclient.feature.profile.presentation.ProfileViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory

object NavRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    // upload is a standalone route; we pass the number via savedStateHandle
    const val UPLOAD = "upload"
    const val DOCUMENTS = "documents"
    const val NOTIFICATIONS = "notifications"
    const val PROMOTIONS = "promotions"
    const val PROFILE = "profile"
}

// Bottom tabs: only Préstamo, Docs, Promos (Avisos & Perfil moved to header)
private val bottomTabs = listOf(
    NavRoutes.HOME,
    NavRoutes.DOCUMENTS,
    NavRoutes.PROMOTIONS
)

// All screens that show the bottom bar (including header-only destinations)
private val mainScreens = bottomTabs + listOf(NavRoutes.NOTIFICATIONS, NavRoutes.PROFILE)

private fun tabLabel(route: String): String = when (route) {
    NavRoutes.HOME -> "Préstamo"
    NavRoutes.DOCUMENTS -> "Docs"
    NavRoutes.PROMOTIONS -> "Promos"
    else -> ""
}

private fun tabIcon(route: String): String = when (route) {
    NavRoutes.HOME -> "🏠"
    NavRoutes.DOCUMENTS -> "📄"
    NavRoutes.PROMOTIONS -> "🏷️"
    else -> ""
}

private val pillTabs = listOf(
    PillTab(route = NavRoutes.HOME, icon = Res.drawable.money_bag, label = "Préstamo"),
    PillTab(route = NavRoutes.DOCUMENTS, icon = Res.drawable.google_docs, label = "Docs"),
    PillTab(route = NavRoutes.PROMOTIONS, icon = Res.drawable.limited_offer, label = "Promos")
)

@Composable
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(KtorNetworkFetcherFactory())
            }
            .build()
    }
    MototaxiTheme {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val showBottomBar = currentRoute in mainScreens
        val showHeader = currentRoute in mainScreens

        // Shared navigation lambdas for header icons
        val navigateToNotifications: () -> Unit = {
            navController.navigate(NavRoutes.NOTIFICATIONS) {
                popUpTo(NavRoutes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
        val navigateToProfile: () -> Unit = {
            navController.navigate(NavRoutes.PROFILE) {
                popUpTo(NavRoutes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
//            topBar = {
//                if (showHeader) {
//                    val sessionManager = koinInject<SessionManager>()
//                    AppHeader(
//                        customerName = sessionManager.getCustomerName(),
//                        onNotificationsClick = navigateToNotifications,
//                        onProfileClick = navigateToProfile
//                    )
//                }
//            },
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.SPLASH,
                ) {
                composable(NavRoutes.SPLASH) {
                    val viewModel = koinViewModel<SplashViewModel>()
                    SplashScreen(
                        viewModel = viewModel,
                        onNavigateToHome = {
                            navController.navigate(NavRoutes.HOME) {
                                popUpTo(NavRoutes.SPLASH) { inclusive = true }
                            }
                        },
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.LOGIN) {
                                popUpTo(NavRoutes.SPLASH) { inclusive = true }
                            }
                        },
                        onForceUpdate = { _ -> },
                        onMaintenance = { _ -> }
                    )
                }

                composable(NavRoutes.LOGIN) {
                    val viewModel = koinViewModel<LoginViewModel>()
                    LoginScreen(
                        viewModel = viewModel,
                        onNavigateToHome = {
                            navController.navigate(NavRoutes.HOME) {
                                popUpTo(NavRoutes.LOGIN) { inclusive = true }
                            }
                        }
                    )
                }

                composable(NavRoutes.HOME) {
                    val viewModel = koinViewModel<LoanViewModel>()
                    val platformActions = koinInject<PlatformActions>()
                    val sessionManager = koinInject<SessionManager>()
                    LoanScreen(
                        viewModel = viewModel,
                        platformActions = platformActions,
                        customerName = sessionManager.getCustomerName(),
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onNavigateToNotifications = navigateToNotifications,
                        onNavigateToProfile = navigateToProfile,
                        onOpenUpload = { installment ->
                            // Pass number via savedStateHandle so Upload composable can read it; avoids Bundle.getString in common code
                            navController.currentBackStackEntry?.savedStateHandle?.set("uploadNumber", installment.number)
                            navController.navigate(NavRoutes.UPLOAD)
                        },
                    )
                }

                // Upload screen — separate destination (no bottom bar)
                composable(NavRoutes.UPLOAD) {
                    // Read number from previousBackStackEntry.savedStateHandle
                    val number = navController.previousBackStackEntry?.savedStateHandle?.get<Int>("uploadNumber")
                     val loanVm = koinViewModel<LoanViewModel>()
                     val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                     val platformActions = koinInject<PlatformActions>()
                     val uploadVm = koinViewModel<com.adt.adtclient.feature.loan.presentation.upload.UploadDocumentViewModel>()

                     when (val s = loanState) {
                         is com.adt.adtclient.core.ui.UiState.Success -> {
                             val loan = s.data
                             val inst = loan.installments.firstOrNull { it.number == number }
                             if (inst != null) {
                                 UploadDocumentScreen(
                                     installment = inst,
                                     onBack = { navController.popBackStack() },
                                     platformActions = platformActions,
                                     onUpload = { _, _ -> /* handled by viewModel */ },
                                     uploadViewModel = uploadVm
                                 )
                             } else {
                                 // no installment found
                                 ErrorFullScreen(title = "Error", message = "Cuota no encontrada", onRetry = { navController.popBackStack() })
                             }
                         }
                         is com.adt.adtclient.core.ui.UiState.Loading -> LoadingOverlay(isVisible = true, message = "CARGANDO...")
                         is com.adt.adtclient.core.ui.UiState.Error -> ErrorFullScreen(title = "Error", message = s.message, onRetry = {})
                         else -> {}
                     }
                }

                composable(NavRoutes.DOCUMENTS) {
                    val viewModel = koinViewModel<DocumentsViewModel>()
                    val platformActions = koinInject<PlatformActions>()
                    val sessionManager = koinInject<SessionManager>()
                    DocumentsScreen(
                        viewModel = viewModel,
                        platformActions = platformActions,
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        customerName = sessionManager.getCustomerName(),
                        onNavigateToNotifications = navigateToNotifications,
                        onNavigateToProfile = navigateToProfile
                    )
                }

                composable(NavRoutes.NOTIFICATIONS) {
                    val viewModel = koinViewModel<NotificationsViewModel>()
                    NotificationsScreen(
                        viewModel = viewModel,
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(NavRoutes.PROMOTIONS) {
                    val viewModel = koinViewModel<PromotionsViewModel>()
                    val sessionManager = koinInject<SessionManager>()
                    PromotionsScreen(
                        viewModel = viewModel,
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onNavigateDeepLink = { deepLink ->
                            navController.navigate(deepLink)
                        },
                        customerName = sessionManager.getCustomerName(),
                        onNavigateToNotifications = navigateToNotifications,
                        onNavigateToProfile = navigateToProfile
                    )
                }

                composable(NavRoutes.PROFILE) {
                    val viewModel = koinViewModel<ProfileViewModel>()
                    ProfileScreen(
                        viewModel = viewModel,
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
                }

                // Floating PillTabBar overlay — transparent, content visible behind
                if (showBottomBar) {
                    PillTabBar(
                        tabs = pillTabs,
                        selectedRoute = currentRoute ?: NavRoutes.HOME,
                        onTabSelected = { route ->
                            if (route != currentRoute) {
                                navController.navigate(route) {
                                    popUpTo(NavRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}