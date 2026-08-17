package com.adt.adtclient

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.account
import adtclient.composeapp.generated.resources.google_docs
import adtclient.composeapp.generated.resources.limited_offer
import adtclient.composeapp.generated.resources.money_bag
import adtclient.composeapp.generated.resources.secure
import adtclient.composeapp.generated.resources.shopping_bag
import adtclient.composeapp.generated.resources.wrench
import adtclient.composeapp.generated.resources.settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.adt.adtclient.feature.preventivemaintenance.presentation.PreventiveMaintenanceScreen
import com.adt.adtclient.feature.preventivemaintenance.presentation.PreventiveMaintenanceViewModel
import com.adt.adtclient.feature.incidentreport.presentation.IncidentReportListScreen
import com.adt.adtclient.feature.incidentreport.presentation.IncidentReportsFeedViewModel
import com.adt.adtclient.feature.incidentreport.presentation.ReporteDetalleScreen
import com.adt.adtclient.domain.model.incidentreport.ReporteResumen
import com.adt.adtclient.feature.incidentreport.presentation.IncidentCategoriesScreen
import com.adt.adtclient.feature.incidentreport.presentation.IncidentCategoriesViewModel
import com.adt.adtclient.feature.incidentreport.presentation.CreateIncidentReportScreen
import com.adt.adtclient.feature.incidentreport.presentation.CreateIncidentReportViewModel
import com.adt.adtclient.feature.incidentreport.sync.IncidentReportSyncCoordinator
import com.adt.adtclient.feature.tracking.presentation.VehicleTrackingScreen
import com.adt.adtclient.feature.tracking.presentation.VehicleTrackingViewModel
import com.adt.adtclient.domain.model.incidentreport.Categoria
import com.adt.adtclient.core.platform.PendingDeepLink
import com.adt.adtclient.core.platform.MaintLog
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text as MText
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.adt.adtclient.core.media.addVideoFrameDecoder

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
    const val MAINTENANCE_PREVENTIVO = "catalog/mantenimiento-preventivo?reglaId={reglaId}"
    // Reportes de incidentes (app del vecino, ver app-logica-movil-kmp.md). Flujo
    // 100% anónimo — no depende de la sesión por placa del resto de estas rutas.
    const val INCIDENT_REPORTS = "incident_reports"
    const val INCIDENT_REPORT_CATEGORIES = "incident_reports/categorias"
    const val INCIDENT_REPORT_CREATE = "incident_reports/crear"
    const val INCIDENT_REPORT_DETAIL = "incident_reports/detalle"
    // Rastreo GPS en vivo del vehículo (Traccar, ver API-traccar-credentials.md) — nueva
    // opción de menú pedida por el usuario, colgada de "Vehículo" junto a
    // Documentos/Mantenimiento/Papeletas.
    const val VEHICLE_TRACKING = "vehicle_tracking"
}

// Bottom tabs: Préstamo, Vehículo, Promos, Tienda, Reportes, Perfil
private val bottomTabs = listOf(
    NavRoutes.HOME,
    NavRoutes.DOCUMENTS,
    NavRoutes.PROMOTIONS,
    NavRoutes.CATALOG,
    NavRoutes.INCIDENT_REPORTS,
    NavRoutes.PROFILE
)

// All screens that show the bottom bar (including header-only destinations)
private val mainScreens = bottomTabs

private val pillTabs = listOf(
    PillTab(route = NavRoutes.HOME, icon = Res.drawable.money_bag, label = "Préstamo"),
    PillTab(route = NavRoutes.DOCUMENTS, icon = Res.drawable.google_docs, label = "Vehículo"),
    PillTab(route = NavRoutes.PROMOTIONS, icon = Res.drawable.limited_offer, label = "Promos"),
    PillTab(route = NavRoutes.CATALOG, icon = Res.drawable.shopping_bag, label = "Tienda"),
    PillTab(route = NavRoutes.INCIDENT_REPORTS, icon = Res.drawable.secure, label = "Reportes"),
    PillTab(route = NavRoutes.PROFILE, icon = Res.drawable.account, label = "Perfil")
)

// Handles both the in-app notifications feed and the system push tap: the raw
// deep link ("adt://mantenimiento/campana/42?vehicle_id=7&regla_id=3&es_oferta=1")
// is never registered as a Compose NavDeepLink (that would require android.net.Uri,
// unavailable in commonMain) — instead it's parsed with plain string ops and
// translated into an internal route, first hopping through Catálogo so "back" from
// the full screen lands on the Productos tab as requested.
// onShown is called right before navigating so the "auto-open on Catálogo entry"
// flow (see composable(NavRoutes.CATALOG) below) knows a pending-maintenance
// full screen was already surfaced this session and doesn't shove the user
// back into it the moment they press back from here.
private fun handleMaintenanceDeepLink(navController: NavHostController, rawLink: String, onShown: () -> Unit) {
    MaintLog.d("App", "handleMaintenanceDeepLink: received rawLink=$rawLink")
    if (!rawLink.contains("mantenimiento/campana")) {
        MaintLog.d("App", "handleMaintenanceDeepLink: link does not match mantenimiento/campana pattern, ignoring")
        return
    }
    val reglaId = extractQueryParam(rawLink, "regla_id")?.toIntOrNull() ?: -1
    MaintLog.d("App", "handleMaintenanceDeepLink: parsed reglaId=$reglaId")
    try {
        MaintLog.d("App", "handleMaintenanceDeepLink: navigating to ${NavRoutes.CATALOG} (Productos)")
        navController.navigate(NavRoutes.CATALOG) { launchSingleTop = true }
        val target = "catalog/mantenimiento-preventivo?reglaId=$reglaId"
        MaintLog.d("App", "handleMaintenanceDeepLink: navigating to full screen route=$target")
        onShown()
        navController.navigate(target)
        MaintLog.d("App", "handleMaintenanceDeepLink: navigation dispatched successfully")
    } catch (e: IllegalArgumentException) {
        // Malformed/unregistered route coming from backend payload; ignore.
        MaintLog.e("App", "handleMaintenanceDeepLink: navigation failed, malformed/unregistered route", e)
    }
}

private fun extractQueryParam(url: String, key: String): String? {
    val query = url.substringAfter('?', "")
    return query.split('&')
        .map { it.split('=', limit = 2) }
        .firstOrNull { it.size == 2 && it[0] == key }
        ?.get(1)
}

@Composable
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(KtorNetworkFetcherFactory())
                // Miniaturas reales de video en la evidencia de reportes de
                // incidentes (EvidenciaTile) — no-op en iOS, ver
                // core/media/VideoFrameDecoderRegistration.kt.
                addVideoFrameDecoder()
            }
            // Caché de imágenes desactivado a pedido del usuario: contenido
            // como el carrusel de "Mi Vehículo" (HU-014, items editables
            // desde Odoo) necesita reflejar la imagen actual siempre, no una
            // copia vieja en memoria/disco de una request anterior con la
            // misma URL. `null` en vez de CachePolicy.DISABLED: esto último
            // solo evita LEER/ESCRIBIR en el caché existente, pero Coil igual
            // reserva la memoria/el archivo de caché; pasar `null` saca el
            // caché por completo.
            .memoryCache(null)
            .diskCache(null)
            .build()
    }
    MototaxiTheme {
        val platformActions = koinInject<PlatformActions>()
        var forceUpdateUrl by remember { mutableStateOf<String?>(null) }
        var maintenanceMessage by remember { mutableStateOf<String?>(null) }
        // Shared across both ways of reaching the maintenance-preventivo full
        // screen (notification deep link vs. organically opening Catálogo, see
        // handleMaintenanceDeepLink and composable(NavRoutes.CATALOG) below) so
        // it only auto-opens once per session no matter which one fires first —
        // otherwise backing out of it from one path re-triggers the other.
        var autoShownPendingMaintenance by rememberSaveable { mutableStateOf(false) }
        // Categoría elegida en IncidentCategoriesScreen, leída por CreateIncidentReportScreen
        // — mismo patrón que loanVm/UploadDocumentScreen: se pasa estado por fuera de la
        // ruta en vez de serializar el objeto completo en los argumentos de navegación.
        var selectedIncidentCategoria by remember { mutableStateOf<Categoria?>(null) }
        // Mismo patrón: el reporte tocado en el feed + el nombre de categoría ya
        // resuelto (el resumen solo trae categoriaId) se pasan por fuera de la
        // ruta hacia ReporteDetalleScreen, en vez de serializarlos en argumentos.
        var selectedReporteDetalle by remember { mutableStateOf<Pair<ReporteResumen, String?>?>(null) }
        val incidentReportSyncCoordinator = koinInject<IncidentReportSyncCoordinator>()
        LaunchedEffect(Unit) { incidentReportSyncCoordinator.start() }
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val showBottomBar = (currentRoute != null) && (currentRoute in mainScreens)

        // Consume a deep link left by a system push tap (cold start or warm,
        // see PendingDeepLink/MainActivity). Re-runs whenever a new link arrives
        // or the route changes, and waits until we're past Splash so it doesn't
        // race with the session-check navigation.
        val pendingDeepLink by PendingDeepLink.flow.collectAsStateWithLifecycle()
        LaunchedEffect(pendingDeepLink, currentRoute) {
            val link = pendingDeepLink
            if (link != null) {
                MaintLog.d(
                    "App",
                    "PendingDeepLink effect: link=$link currentRoute=$currentRoute " +
                        if (currentRoute == null || currentRoute == NavRoutes.SPLASH) "(waiting, still on splash/no route)" else "(consuming now)"
                )
            }
            if (link != null && currentRoute != null && currentRoute != NavRoutes.SPLASH) {
                PendingDeepLink.clear()
                handleMaintenanceDeepLink(navController, link) { autoShownPendingMaintenance = true }
            }
        }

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

                    // Carrusel de items configurables desde Odoo (HU-014, ver
                    // context/API-content-items.md) — sección "mi_vehiculo".
                    // Se muestra como overlay fullscreen (ver
                    // ContentItemsFullScreenOverlay) al entrar a esta pestaña,
                    // NO embebido dentro de MiVehiculoScreen — decisión
                    // explícita del usuario tras ver el resultado embebido.
                    val contentItemsVm = koinViewModel<com.adt.adtclient.feature.contentitems.presentation.ContentItemsViewModel>(
                        parameters = { parametersOf("PROM_VEHICLE") }
                    )
                    val contentItemsState by contentItemsVm.uiState.collectAsStateWithLifecycle()
                    val contentItems = (contentItemsState as? com.adt.adtclient.core.ui.UiState.Success)?.data ?: emptyList()

                    // Swipe-refresh de "Mi Vehículo": lo único que puede
                    // cambiar sin que el usuario haga nada (contenido editado
                    // en Odoo) es el carrusel — se resetea solo cuando
                    // contentItemsState deja Loading, tanto si terminó bien
                    // como con error, para no dejar el spinner trabado.
                    var isRefreshing by remember { mutableStateOf(false) }
                    LaunchedEffect(contentItemsState) {
                        if (contentItemsState !is com.adt.adtclient.core.ui.UiState.Loading) {
                            isRefreshing = false
                        }
                    }

                    // `remember` (no rememberSaveable) a propósito: este
                    // composable se recompone desde cero cada vez que se
                    // re-navega a esta pestaña (popUpTo+restoreState del
                    // PillTabBar solo preserva ViewModels/scroll, no esta
                    // composición), así que vuelve a `true` cada vez que se
                    // entra — "se debe mostrar todo el tiempo que ingrese",
                    // pedido explícito del usuario.
                    var showContentItemsOverlay by remember { mutableStateOf(true) }

                    val onContentItemDeepLink: (String) -> Unit = { deepLink ->
                        try {
                            navController.navigate(deepLink)
                        } catch (_: IllegalArgumentException) {
                            // Deep link configurado en Odoo pero apunta a una
                            // ruta que no existe en esta versión de la app —
                            // se ignora en vez de crashear.
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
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
                            onVehicleTrackingClick = {
                                navController.navigate(NavRoutes.VEHICLE_TRACKING)
                            },
                            unreadCount = unreadCount,
                            isRefreshing = isRefreshing,
                            onRefresh = {
                                isRefreshing = true
                                contentItemsVm.load()
                            }
                        )

                        if (showContentItemsOverlay && contentItems.isNotEmpty()) {
                            com.adt.adtclient.feature.contentitems.presentation.ContentItemsFullScreenOverlay(
                                items = contentItems,
                                onDeepLink = onContentItemDeepLink,
                                onClose = { showContentItemsOverlay = false },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                composable(NavRoutes.VEHICLE_TRACKING) {
                    val viewModel = koinViewModel<VehicleTrackingViewModel>()
                    VehicleTrackingScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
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
                            MaintLog.d("App", "Notifications feed: tapped notification with deepLink=$deepLink")
                            if (deepLink.startsWith("adt://mantenimiento/")) {
                                handleMaintenanceDeepLink(navController, deepLink) { autoShownPendingMaintenance = true }
                            } else {
                                try {
                                    navController.navigate(deepLink)
                                } catch (_: IllegalArgumentException) {
                                    // Ignore invalid internal routes coming from backend payload.
                                }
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

                    // Flujo B (sin notificación): al entrar a Productos, se consulta
                    // /pendientes igual que dispararía una notificación, y si hay algo
                    // pendiente se abre el mismo full screen automáticamente. Comparte
                    // el flag `autoShownPendingMaintenance` con el flujo A (deep link de
                    // notificación, ver handleMaintenanceDeepLink) para que solo se abra
                    // una vez por sesión sin importar cuál de los dos disparó primero —
                    // si no, al volver con "back" desde el full screen (abierto por el
                    // otro flujo) este efecto lo reabriría de inmediato.
                    val preventiveMaintenanceVm = koinViewModel<PreventiveMaintenanceViewModel>()
                    val pendientesState by preventiveMaintenanceVm.uiState.collectAsStateWithLifecycle()
                    val pendingMaintenanceItems = (pendientesState as? com.adt.adtclient.core.ui.UiState.Success)?.data ?: emptyList()
                    LaunchedEffect(pendientesState) {
                        val state = pendientesState
                        if (!autoShownPendingMaintenance && state is com.adt.adtclient.core.ui.UiState.Success && state.data.isNotEmpty()) {
                            MaintLog.d("App", "Catálogo: ${state.data.size} mantenimiento(s) pendiente(s), abriendo full screen automáticamente")
                            autoShownPendingMaintenance = true
                            try {
                                // Navigate without the query part: reglaId's defaultValue (-1)
                                // kicks in, meaning "open the pager, don't highlight any item".
                                navController.navigate("catalog/mantenimiento-preventivo")
                            } catch (_: IllegalArgumentException) { }
                        }
                    }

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
                        unreadCount = unreadCount,
                        pendingMaintenanceItems = pendingMaintenanceItems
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

                composable(
                    route = NavRoutes.MAINTENANCE_PREVENTIVO,
                    arguments = listOf(navArgument("reglaId") { type = NavType.IntType; defaultValue = -1 })
                ) { backStackEntry ->
                    val reglaId = backStackEntry.arguments?.getInt("reglaId")?.takeIf { it >= 0 }
                    MaintLog.d("App", "Full screen opened: catalog/mantenimiento-preventivo highlightReglaId=$reglaId")
                    val viewModel = koinViewModel<PreventiveMaintenanceViewModel>()
                    PreventiveMaintenanceScreen(
                        viewModel = viewModel,
                        highlightReglaId = reglaId,
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.INCIDENT_REPORTS) {
                    val viewModel = koinViewModel<IncidentReportsFeedViewModel>()
                    IncidentReportListScreen(
                        viewModel = viewModel,
                        onCreateReport = { navController.navigate(NavRoutes.INCIDENT_REPORT_CATEGORIES) },
                        onReporteClick = { reporte, categoriaNombre ->
                            selectedReporteDetalle = reporte to categoriaNombre
                            navController.navigate(NavRoutes.INCIDENT_REPORT_DETAIL)
                        }
                    )
                }

                composable(NavRoutes.INCIDENT_REPORT_DETAIL) {
                    val seleccion = selectedReporteDetalle
                    if (seleccion == null) {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    } else {
                        val platformActions = koinInject<PlatformActions>()
                        ReporteDetalleScreen(
                            reporte = seleccion.first,
                            categoriaNombre = seleccion.second,
                            platformActions = platformActions,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(NavRoutes.INCIDENT_REPORT_CATEGORIES) {
                    val viewModel = koinViewModel<IncidentCategoriesViewModel>()
                    IncidentCategoriesScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onCategoriaSelected = { categoria ->
                            selectedIncidentCategoria = categoria
                            navController.navigate(NavRoutes.INCIDENT_REPORT_CREATE)
                        }
                    )
                }

                composable(NavRoutes.INCIDENT_REPORT_CREATE) {
                    val categoria = selectedIncidentCategoria
                    if (categoria == null) {
                        // Se llegó sin pasar por la selección de categoría (p. ej. proceso
                        // recreado por el SO) — no hay nada que renderizar, volver atrás.
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    } else {
                        val viewModel = koinViewModel<CreateIncidentReportViewModel>()
                        CreateIncidentReportScreen(
                            viewModel = viewModel,
                            categoria = categoria,
                            onBack = { navController.popBackStack() },
                            onSubmitted = {
                                selectedIncidentCategoria = null
                                // Mismo patrón que usa el PillTabBar para cambiar de tab (ver
                                // onTabSelected más abajo) — popUpTo ancla en HOME, que siempre
                                // está en el back stack, en vez de en INCIDENT_REPORTS. Un
                                // popUpTo cuyo destino NO está en el stack (p. ej. tras una
                                // recreación de proceso al volver de la cámara/grabadora del
                                // picker) puede terminar vaciando todo hasta SPLASH, que
                                // redirige automáticamente a HOME por tener sesión activa —
                                // eso es lo que se veía como "me manda a la vista de cuentas".
                                try {
                                    navController.navigate(NavRoutes.INCIDENT_REPORTS) {
                                        popUpTo(NavRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                } catch (_: IllegalArgumentException) { }
                            }
                        )
                    }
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