package com.adt.adtclient

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.account
import adtclient.composeapp.generated.resources.google_docs
import adtclient.composeapp.generated.resources.limited_offer
import adtclient.composeapp.generated.resources.money_bag
import adtclient.composeapp.generated.resources.shopping_bag
import adtclient.composeapp.generated.resources.wrench
import adtclient.composeapp.generated.resources.settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.storage.SessionManager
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
import com.adt.adtclient.feature.papeletas.presentation.PapeletasScreen
import com.adt.adtclient.feature.papeletas.presentation.PapeletasViewModel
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
import com.adt.adtclient.feature.catalog.presentation.list.ProductListScreen
import com.adt.adtclient.feature.catalog.presentation.list.ProductListViewModel
import com.adt.adtclient.feature.catalog.presentation.detail.ProductDetailScreen
import com.adt.adtclient.feature.catalog.presentation.detail.ProductDetailViewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text as MText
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
    const val VEHICLE_DOCUMENTS = "vehicle_documents"
        const val PAPELETAS = "papeletas"
    const val NOTIFICATIONS = "notifications"
    const val PROMOTIONS = "promotions"
    const val PROFILE = "profile"
    const val MAINTENANCE = "maintenance"
    const val CREATE_MAINTENANCE = "create_maintenance"
    const val CREATE_PAPELETA = "create_papeleta"
    const val CATALOG = "catalog"
    const val PRODUCT_DETAIL = "catalog/product/{productId}"
}

// Bottom tabs: Préstamo, Vehículo, Promos, Tienda, Perfil
private val bottomTabs = listOf(
    NavRoutes.HOME,
    NavRoutes.DOCUMENTS,
    NavRoutes.PROMOTIONS,
    NavRoutes.CATALOG,
    NavRoutes.PROFILE
)

// All screens that show the bottom bar (including header-only destinations)
private val mainScreens = bottomTabs

private val pillTabs = listOf(
    PillTab(route = NavRoutes.HOME, icon = Res.drawable.money_bag, label = "Préstamo"),
    PillTab(route = NavRoutes.DOCUMENTS, icon = Res.drawable.google_docs, label = "Vehículo"),
    PillTab(route = NavRoutes.PROMOTIONS, icon = Res.drawable.limited_offer, label = "Promos"),
    PillTab(route = NavRoutes.CATALOG, icon = Res.drawable.shopping_bag, label = "Tienda"),
    PillTab(route = NavRoutes.PROFILE, icon = Res.drawable.account, label = "Perfil")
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
        val platformActions = koinInject<PlatformActions>()
        var forceUpdateUrl by remember { mutableStateOf<String?>(null) }
        var maintenanceMessage by remember { mutableStateOf<String?>(null) }
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val showBottomBar = (currentRoute != null) && (currentRoute in mainScreens)

        // Shared navigation lambdas for header icons
        val navigateToNotifications: () -> Unit = {
            try {
                navController.navigate(NavRoutes.NOTIFICATIONS) {
                    popUpTo(NavRoutes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            } catch (_: IllegalArgumentException) {
                // Destination not yet registered; ignore to avoid crash. Navigation will work after composition.
            }
        }
        val navigateToProfile: () -> Unit = {
            try {
                navController.navigate(NavRoutes.PROFILE) {
                    popUpTo(NavRoutes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            } catch (_: IllegalArgumentException) {
                // Destination not yet registered; ignore to avoid crash.
            }
        }

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                        onForceUpdate = { url -> forceUpdateUrl = url },
                        onMaintenance = { msg -> maintenanceMessage = msg }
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
                        onOpenUpload = {
                            navController.navigate(NavRoutes.UPLOAD)
                        },
                    )
                }

                composable(NavRoutes.UPLOAD) {
                     val loanVm = koinViewModel<LoanViewModel>()
                     val uploadVm = koinViewModel<UploadDocumentViewModel>()
                     val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                     val platformActions = koinInject<PlatformActions>()

                     when (val s = loanState) {
                         is com.adt.adtclient.core.ui.UiState.Success -> {
                             val loan = s.data
                             UploadDocumentScreen(
                                 installments = loan.installments,
                                 creditoId = loan.id,
                                 onBack = { navController.popBackStack() },
                                 platformActions = platformActions,
                                 uploadViewModel = uploadVm,
                                 onUpload = { _, _ -> /* handled by viewModel */ },
                             )
                         }
                         is com.adt.adtclient.core.ui.UiState.Loading -> LoadingOverlay(isVisible = true, message = "CARGANDO...")
                         is com.adt.adtclient.core.ui.UiState.Error -> ErrorFullScreen(title = "Error", message = s.message, onRetry = {})
                         else -> {}
                     }
                }

                composable(NavRoutes.DOCUMENTS) {
                    val sessionManager = koinInject<SessionManager>()
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

                    com.adt.adtclient.feature.documents.presentation.MiVehiculoScreen(
                        customerName = sessionManager.getCustomerName(),
                        onNotificationsClick = navigateToNotifications,
                        onProfileClick = navigateToProfile,
                        onDocumentosClick = {
                            navController.navigate(NavRoutes.VEHICLE_DOCUMENTS)
                        },
                        onMantenimientoTVSClick = {
                            navController.navigate(NavRoutes.MAINTENANCE)
                        },
                        onPapeletasClick = {
                            navController.navigate(NavRoutes.PAPELETAS)
                        },
                        unreadCount = unreadCount
                    )
                }

                composable(NavRoutes.VEHICLE_DOCUMENTS) {
                    val viewModel = koinViewModel<DocumentsViewModel>()
                    val platformActions = koinInject<PlatformActions>()
                    val sessionManager = koinInject<SessionManager>()
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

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
                        onNavigateToProfile = navigateToProfile,
                        onBack = { navController.popBackStack() },
                        unreadCount = unreadCount
                    )
                }

                composable(NavRoutes.PAPELETAS) {
                    val viewModel = koinViewModel<PapeletasViewModel>()
                    val platformActions = koinInject<PlatformActions>()
                    val sessionManager = koinInject<SessionManager>()
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

                    PapeletasScreen(
                        viewModel = viewModel,
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                        },
                        customerName = sessionManager.getCustomerName(),
                        onBack = { navController.popBackStack() },
                        onNavigateToCreate = {
                            navController.navigate(NavRoutes.CREATE_PAPELETA)
                        },
                        unreadCount = unreadCount
                    )
                }

                composable(NavRoutes.CREATE_PAPELETA) {
                    val viewModel = koinViewModel<PapeletasViewModel>()
                    val platformActions = koinInject<PlatformActions>()
                    val sessionManager = koinInject<SessionManager>()

                    com.adt.adtclient.feature.papeletas.presentation.CreatePapeletaScreen(
                        onBack = { navController.popBackStack() },
                        platformActions = platformActions,
                        sessionManager = sessionManager,
                        registerPapeleta = { req, onSuccess, onError -> 
                            viewModel.registerPapeleta(req, onSuccess, onError) 
                        }
                    )
                }

                composable(NavRoutes.MAINTENANCE) {
                    val platformActions = koinInject<PlatformActions>()
                    val sessionManager = koinInject<SessionManager>()
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

                    com.adt.adtclient.feature.maintenance.presentation.MaintenanceScreen(
                         platformActions = platformActions,
                         onNavigateToLogin = {
                             navController.navigate(NavRoutes.LOGIN) {
                                 popUpTo(0) { inclusive = true }
                             }
                         },
                         customerName = sessionManager.getCustomerName(),
                         onNavigateToNotifications = navigateToNotifications,
                         onNavigateToProfile = navigateToProfile,
                         onBack = { navController.popBackStack() },
                         onOpenCreateMaintenance = {
                             try {
                                 navController.navigate(NavRoutes.CREATE_MAINTENANCE) {
                                     launchSingleTop = true
                                 }
                             } catch (_: IllegalArgumentException) { }
                         },
                         unreadCount = unreadCount
                     )
                 }

                composable(NavRoutes.CREATE_MAINTENANCE) {
                    val maintenanceVm = koinViewModel<com.adt.adtclient.feature.maintenance.presentation.MaintenanceViewModel>()
                    val platformActions = koinInject<PlatformActions>()
                    val sessionManager = koinInject<SessionManager>()

                    com.adt.adtclient.feature.maintenance.presentation.CreateMaintenanceScreen(
                        onBack = { navController.popBackStack() },
                        platformActions = platformActions,
                        sessionManager = sessionManager,
                        createMaintenance = { req, onSuccess, onError -> maintenanceVm.createMaintenance(req, onSuccess, onError) }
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
                        },
                        onBack = { navController.popBackStack() },
                        onNavigateDeepLink = { deepLink ->
                            try {
                                navController.navigate(deepLink)
                            } catch (_: IllegalArgumentException) {
                                // Ignore invalid internal routes coming from backend payload.
                            }
                        }
                    )
                }

                composable(NavRoutes.PROMOTIONS) {
                    val viewModel = koinViewModel<PromotionsViewModel>()
                    val sessionManager = koinInject<SessionManager>()
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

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
                        onNavigateToProfile = navigateToProfile,
                        unreadCount = unreadCount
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
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.CATALOG) {
                    val viewModel = koinViewModel<ProductListViewModel>()
                    val sessionManager = koinInject<SessionManager>()
                    val loanVm = koinViewModel<com.adt.adtclient.feature.loan.presentation.home.LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

                    ProductListScreen(
                        viewModel = viewModel,
                        customerName = sessionManager.getCustomerName(),
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onNavigateToNotifications = navigateToNotifications,
                        onNavigateToProfile = navigateToProfile,
                        onNavigateToDetail = { productId ->
                            navController.navigate("catalog/product/$productId")
                        },
                        unreadCount = unreadCount
                    )
                }

                composable(
                    route = NavRoutes.PRODUCT_DETAIL,
                    arguments = listOf(navArgument("productId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val productId = backStackEntry.arguments?.getInt("productId") ?: 0
                    val viewModel = koinViewModel<ProductDetailViewModel>(
                        parameters = { parametersOf(productId) }
                    )
                    ProductDetailScreen(
                        viewModel = viewModel,
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
                }

                if (showBottomBar) {
                    PillTabBar(
                        tabs = pillTabs,
                        selectedRoute = currentRoute ?: NavRoutes.HOME,
                        onTabSelected = { route ->
                            if (route != currentRoute) {
                                try {
                                    navController.navigate(route) {
                                        popUpTo(NavRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                } catch (_: IllegalArgumentException) {
                                    // Destination might not be registered yet (NavHost not composed). Ignore to avoid crash.
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
                // Force update dialog (blocking): ask user to update in store
                if (forceUpdateUrl != null) {
                    AlertDialog(
                        onDismissRequest = { /* prevent accidental dismiss */ },
                        title = { MText(text = "Actualización requerida") },
                        text = { MText(text = "Hay una actualización obligatoria disponible. Por favor actualiza la aplicación para continuar.") },
                        confirmButton = {
                            TextButton(onClick = {
                                val url = forceUpdateUrl
                                forceUpdateUrl = null
                                if (url != null) platformActions.openUrl(url)
                            }) { MText(text = "Actualizar") }
                        }
                    )
                }

                // Maintenance dialog: show message and allow navigating to Maintenance screen
                if (maintenanceMessage != null) {
                    AlertDialog(
                        onDismissRequest = { maintenanceMessage = null },
                        title = { MText(text = "Mantenimiento") },
                        text = { MText(text = maintenanceMessage ?: "La aplicación está en mantenimiento.") },
                        confirmButton = {
                            TextButton(onClick = {
                                maintenanceMessage = null
                                try {
                                    navController.navigate(NavRoutes.MAINTENANCE)
                                } catch (_: IllegalArgumentException) { }
                            }) { MText(text = "Ver detalles") }
                        }
                    )
                }
            }
        }
    }
}