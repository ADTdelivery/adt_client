package com.adt.adtclient

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.account
import adtclient.composeapp.generated.resources.dashboard
import adtclient.composeapp.generated.resources.google_docs
import adtclient.composeapp.generated.resources.limited_offer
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
import com.adt.adtclient.feature.registration.presentation.RegisterClientScreen
import com.adt.adtclient.feature.registration.presentation.RegisterClientViewModel
// DocumentsScreen ya no se importa acá: NavRoutes.VEHICLE_DOCUMENTS dejó de
// mostrarla (ver composable(NavRoutes.VEHICLE_DOCUMENTS) más abajo) — el
// archivo/composable sigue existiendo en feature/documents, quedó orphaned.
import com.adt.adtclient.feature.documents.presentation.DocumentsViewModel
// Mismo motivo para PapeletasScreen: NavRoutes.PAPELETAS ahora muestra
// TicketsListScreen (feature/vehiclehome).
import com.adt.adtclient.feature.papeletas.presentation.PapeletasViewModel
// LoanScreen: NavRoutes.HOME dejó de mostrarla en el rediseño del dashboard
// (2026-08-22), pero volvió a importarse acá — reconectada en NavRoutes.LOAN
// (2026-08-23), segundo ítem del bottom nav recortado de "Mi Vehículo".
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
import com.adt.adtclient.feature.incidentreport.presentation.CapturarEvidenciaScreen
import com.adt.adtclient.domain.model.incidentreport.TipoMultimedia
import com.adt.adtclient.feature.incidentreport.sync.IncidentReportSyncCoordinator
// 2026-08-26: NavRoutes.VEHICLE_TRACKING había pasado a mostrar
// VehicleLocationScreen (feature/vehiclehome, header simplificado) — se
// revirtió a VehicleTrackingScreen porque esa versión nueva no traía nada
// del detalle real de Traccar (pills de señal/batería/encendido, dirección,
// resumen de viaje, detalle técnico: lat/lng, hora del fix, satélites, horas
// de motor) ni botón de regreso. VehicleLocationScreen queda sin usar.
import com.adt.adtclient.feature.tracking.presentation.VehicleTrackingScreen
import com.adt.adtclient.feature.tracking.presentation.VehicleTrackingViewModel
import com.adt.adtclient.domain.model.incidentreport.Categoria
import com.adt.adtclient.core.platform.PendingDeepLink
import com.adt.adtclient.core.platform.MaintLog
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.savedstate.read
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
import kotlinx.coroutines.flow.collectLatest

// Pedido explícito del usuario (2026-08-25): un invitado que toca "Mi
// Vehículo" (NavRoutes.VEHICLE_HOME) se redirige acá en vez de ver
// GuestVehiclePromoScreen — ver el `if (sessionManager.isGuestUser())` de
// más abajo.
private const val GUEST_VEHICLE_FACEBOOK_URL = "https://www.facebook.com/profile.php?id=61581656594339"

object NavRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER_CLIENT = "register_client"
    const val HOME = "home"
    // LoanScreen (pagos/cuotas) — vivía en NavRoutes.HOME hasta el rediseño
    // del dashboard (2026-08-22); quedó sin ruta propia ("dejarlo sin botón
    // por ahora"). Reconectada acá (2026-08-23) como segundo ítem del bottom
    // nav recortado de "Mi Vehículo" — ruta nueva y aparte, no reemplaza HOME.
    const val LOAN = "loan"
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
    // Raíz del tab "Reportes" — cámara en vivo de "Capturar evidencia"
    // (mockup context/screen_security.png). INCIDENT_REPORTS (el feed) pasó a
    // ser secundario, alcanzable solo desde el banner de historial de acá.
    const val INCIDENT_REPORT_CAPTURE = "incident_reports/captura"
    const val INCIDENT_REPORT_CATEGORIES = "incident_reports/categorias"
    const val INCIDENT_REPORT_CREATE = "incident_reports/crear"
    const val INCIDENT_REPORT_DETAIL = "incident_reports/detalle"
    // Rastreo GPS en vivo del vehículo (Traccar, ver API-traccar-credentials.md) — nueva
    // opción de menú pedida por el usuario, colgada de "Vehículo" junto a
    // Documentos/Mantenimiento/Papeletas.
    const val VEHICLE_TRACKING = "vehicle_tracking"
    // Nueva pantalla "Mi Vehículo" (feature/vehiclehome, 2026-08-23, prompt-spec
    // "GestiMoto — Rediseño de Home y flujo de pago") — reemplaza a DOCUMENTS
    // como destino del card "Mi Vehículo" del dashboard. Pantalla enteramente
    // nueva, no reusa `MiVehiculoScreen` (que sigue existiendo en DOCUMENTS,
    // solo quedó sin ningún botón que la alcance, mismo criterio que LoanScreen
    // en su momento). VEHICLE_HOME reemplaza a DOCUMENTS en `bottomTabs`.
    const val VEHICLE_HOME = "vehicle_home"
    const val PAYMENT_FLOW = "payment_flow"
    const val ATTACH_VOUCHER = "attach_voucher"
    const val PAYMENT_UNDER_REVIEW = "payment_under_review"
    // Historial/cronograma completo de cuotas — fila "Pagos realizados y
    // próximos" del CreditCard (spec 3.1), quedaba en TODO, pedida acá.
    const val PAYMENT_HISTORY = "payment_history"
    // Módulo "Beneficios" (spec 3.13) — banner del dashboard, quedaba en TODO.
    const val SERVICES_LIST = "services_list"
    const val SERVICE_DETAIL = "service_detail"
}

// Bottom tabs: Inicio, Vehículo, Promos, Tienda, Reportes, Perfil
// NavRoutes.VEHICLE_HOME reemplaza a NavRoutes.DOCUMENTS acá (2026-08-23) —
// la pill "Vehículo" ahora apunta a la nueva pantalla "Mi Vehículo", no a la
// vieja `MiVehiculoScreen`.
private val bottomTabs = listOf(
    NavRoutes.HOME,
    NavRoutes.VEHICLE_HOME,
    NavRoutes.PROMOTIONS,
    NavRoutes.CATALOG,
    NavRoutes.INCIDENT_REPORT_CAPTURE,
    NavRoutes.PROFILE
)

// All screens that show the bottom bar (including header-only destinations).
// Tres excepciones entre los tabs, mismo mecanismo para las tres: siguen
// siendo el destino de navegación de su pill (bottomTabs/pillTabs), pero son
// pantalla completa — sin bottom bar mientras están activas.
// - INCIDENT_REPORT_CAPTURE: cámara en vivo, calca el mockup, a pedido
//   explícito del usuario.
// - HOME: nuevo dashboard (HomeDashboardScreen, 2026-08-22) — pantalla
//   genuinamente independiente del resto de la app, el mockup del prompt no
//   tiene navegación inferior, así que tampoco debía flotar acá encima.
// - CATALOG: pedido explícito del usuario (2026-08-22) — al entrar desde el
//   card "Tienda de repuesto" del dashboard no se veía el bottom nav (mismo
//   comportamiento que Seguridad/INCIDENT_REPORT_CAPTURE), y como
//   `showBottomBar` es por ruta (no por origen de la navegación), la única
//   forma de igualarlo es que CATALOG tampoco lo muestre nunca, ni siquiera
//   entrando por el pill "Tienda" normal.
// - PROMOTIONS: mismo pedido explícito del usuario (2026-08-23) al conectar
//   el card "Novedades y Noticias" del dashboard — "esa sola pantalla" sin
//   bottom nav, mismo criterio que las tres anteriores.
// - PROFILE: mismo pedido explícito del usuario (2026-08-23) al confirmar
//   que el avatar del dashboard ya abría Perfil — "igual que las demás
//   pantallas, debería solo abrir la pantalla del perfil y no todo el
//   navigation", mismo criterio/mecanismo que las tres anteriores.
// - VEHICLE_HOME: pedido explícito del usuario (2026-08-23) — "ya no lo
//   necesitamos" tras agregar el flujo de pago propio (CreditCard →
//   PaymentFlowScreen) a la nueva pantalla "Mi Vehículo"; el bottom nav de
//   2 ítems (Vehículo + Préstamo) que tenía esta pantalla se retiró por
//   completo. Con esta exclusión `mainScreens` queda vacía — el bottom nav
//   ya no se muestra en ninguna pantalla de la app (las 6 `bottomTabs`
//   están excluidas), pero se deja `PillTabBar`/`pillTabs`/`bottomTabs`
//   intactos como mecanismo reusable por si una pantalla futura lo necesita.
private val mainScreens = bottomTabs - NavRoutes.INCIDENT_REPORT_CAPTURE - NavRoutes.HOME - NavRoutes.CATALOG - NavRoutes.PROMOTIONS - NavRoutes.PROFILE - NavRoutes.VEHICLE_HOME

private val pillTabs = listOf(
    // Ícono/label actualizados: NavRoutes.HOME ya no muestra LoanScreen
    // (pagos/cuotas) sino el nuevo dashboard general — "Préstamo"/money_bag
    // dejaron de describir el contenido real de este tab.
    PillTab(route = NavRoutes.HOME, icon = Res.drawable.dashboard, label = "Inicio"),
    // Repointed a VEHICLE_HOME (2026-08-23) — mismo ícono/label, nuevo destino.
    PillTab(route = NavRoutes.VEHICLE_HOME, icon = Res.drawable.google_docs, label = "Vehículo"),
    PillTab(route = NavRoutes.PROMOTIONS, icon = Res.drawable.limited_offer, label = "Promos"),
    PillTab(route = NavRoutes.CATALOG, icon = Res.drawable.shopping_bag, label = "Tienda"),
    PillTab(route = NavRoutes.INCIDENT_REPORT_CAPTURE, icon = Res.drawable.secure, label = "Reportes"),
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
        // Evidencia (tipo + path local) capturada en CapturarEvidenciaScreen —
        // mismo patrón: se pasa por fuera de la ruta hacia CreateIncidentReportScreen,
        // que la precarga en el formulario apenas entra.
        var evidenciaCapturada by remember { mutableStateOf<Pair<TipoMultimedia, String>?>(null) }
        // Selección de cuotas a pagar hecha en PaymentFlowScreen (feature/vehiclehome,
        // 2026-08-23) — se pasa por fuera de la ruta hacia AttachVoucherScreen, mismo
        // patrón que arriba (evita serializar `InstallmentDistribuida` en argumentos).
        var pagoSeleccion by remember {
            mutableStateOf<Pair<List<com.adt.adtclient.feature.loan.presentation.upload.InstallmentDistribuida>, Double>?>(null)
        }
        // Reporte del voucher recién enviado en AttachVoucherScreen — leído por
        // PaymentUnderReviewScreen, mismo patrón.
        var pagoReporte by remember {
            mutableStateOf<com.adt.adtclient.feature.vehiclehome.presentation.VoucherReportSummary?>(null)
        }
        // Beneficio tocado en BenefitsHubScreen — leído por BenefitDetailScreen,
        // mismo patrón (nombre de variable sin renombrar para minimizar el diff).
        var selectedServicio by remember { mutableStateOf<com.adt.adtclient.domain.model.Beneficio?>(null) }
        val incidentReportSyncCoordinator = koinInject<IncidentReportSyncCoordinator>()
        LaunchedEffect(Unit) { incidentReportSyncCoordinator.start() }
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        // El bottom nav de 2 ítems que compartían VEHICLE_HOME/LOAN se retiró
        // (2026-08-23, "ya no lo necesitamos") — ya no hace falta sumar
        // NavRoutes.LOAN acá aparte, `mainScreens` (vacía por ahora) alcanza.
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
                        },
                        onRegisterClicked = {
                            navController.navigate(NavRoutes.REGISTER_CLIENT)
                        }
                    )
                }

                // Flujo "Registrar cliente", alcanzable desde "¿No estás
                // registrado? Únete a la flota" en el login (antes abría
                // Facebook). Sin backend propio todavía — ver
                // RegisterClientViewModel.submit() — así que `onRegistered`
                // navega a Home igual, pedido explícito del usuario, aunque
                // no haya una sesión real detrás (sin placa/token guardados).
                // Mismo patrón de `popUpTo(NavRoutes.LOGIN){inclusive=true}`
                // que usa el login exitoso, para que Home quede como raíz del
                // stack y no se pueda volver atrás al login/registro.
                composable(NavRoutes.REGISTER_CLIENT) {
                    val viewModel = koinViewModel<RegisterClientViewModel>()
                    RegisterClientScreen(
                        viewModel = viewModel,
                        platformActions = platformActions,
                        onExit = { navController.popBackStack() },
                        onRegistered = {
                            navController.navigate(NavRoutes.HOME) {
                                popUpTo(NavRoutes.LOGIN) { inclusive = true }
                            }
                        }
                    )
                }

                // Reemplaza a LoanScreen como pantalla que se muestra al iniciar
                // sesión — decisión explícita del usuario 2026-08-22. LoanScreen
                // (pagos/cuotas/"Pagar") queda sin ningún botón que la alcance por
                // ahora, a pedido explícito ("dejarlo sin botón por ahora") — el
                // archivo/composable sigue existiendo en el código, solo se
                // desconectó de la navegación. Mismo motivo, NavRoutes.UPLOAD
                // queda igual de inalcanzable (antes solo se llegaba desde
                // LoanScreen.onOpenUpload) — no es un descuido nuevo, es la misma
                // decisión ya tomada, no algo para "arreglar" por separado.
                composable(NavRoutes.HOME) {
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val sessionManager = koinInject<SessionManager>()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

                    com.adt.adtclient.feature.home.presentation.HomeDashboardScreen(
                        customerName = sessionManager.getCustomerName(),
                        unreadCount = unreadCount,
                        isLoading = loanState is com.adt.adtclient.core.ui.UiState.Loading,
                        onNotificationsClick = navigateToNotifications,
                        onProfileClick = navigateToProfile,
                        // Mi Vehículo → NavRoutes.VEHICLE_HOME (2026-08-23,
                        // pantalla nueva, feature/vehiclehome — no la vieja
                        // MiVehiculoScreen/DOCUMENTS). Mismo patrón de siempre.
                        // A diferencia de Seguridad/Tienda/Promos/Perfil, esta
                        // pantalla SÍ debe mostrar bottom nav (pedido explícito),
                        // por eso VEHICLE_HOME nunca se agregó a la exclusión de
                        // `mainScreens`.
                        onMiVehiculoClick = {
                            try {
                                navController.navigate(NavRoutes.VEHICLE_HOME) {
                                    popUpTo(NavRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            } catch (_: IllegalArgumentException) { }
                        },
                        // Seguridad → misma pantalla que el tab "Reportes" (cámara en
                        // vivo de Capturar evidencia, mockup context/screen_security.png)
                        // — mismo patrón popUpTo(HOME){saveState=true} que usa el
                        // PillTabBar para cambiar de tab (ver onTabSelected más abajo).
                        onSeguridadClick = {
                            try {
                                navController.navigate(NavRoutes.INCIDENT_REPORT_CAPTURE) {
                                    popUpTo(NavRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            } catch (_: IllegalArgumentException) { }
                        },
                        // Tienda → tab "Tienda" (catálogo de repuestos), mismo patrón.
                        onTiendaClick = {
                            try {
                                navController.navigate(NavRoutes.CATALOG) {
                                    popUpTo(NavRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            } catch (_: IllegalArgumentException) { }
                        },
                        // Novedades y Noticias → tab "Promos" (NavRoutes.PROMOTIONS,
                        // el feed de ofertas/avisos más parecido a "noticias" que hay
                        // en el bottom nav — confirmado con el usuario), mismo patrón.
                        onNovedadesClick = {
                            try {
                                navController.navigate(NavRoutes.PROMOTIONS) {
                                    popUpTo(NavRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            } catch (_: IllegalArgumentException) { }
                        }
                    )
                }

                // LoanScreen (pagos/cuotas) reconectada acá — segundo ítem del
                // bottom nav recortado que muestra "Mi Vehículo" (pedido
                // explícito del usuario, 2026-08-23: "el segundo tab debe ser
                // Loan y no el profile"). Mismo wiring que tenía cuando vivía
                // en NavRoutes.HOME, solo que ahora es una ruta propia.
                composable(NavRoutes.LOAN) {
                    val loanVm = koinViewModel<LoanViewModel>()
                    val platformActions = koinInject<PlatformActions>()
                    val sessionManager = koinInject<SessionManager>()

                    LoanScreen(
                        viewModel = loanVm,
                        platformActions = platformActions,
                        customerName = sessionManager.getCustomerName(),
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onNavigateToNotifications = navigateToNotifications,
                        onNavigateToProfile = navigateToProfile,
                        onOpenUpload = { navController.navigate(NavRoutes.UPLOAD) }
                    )
                }

                // Nueva pantalla "Mi Vehículo" (feature/vehiclehome, 2026-08-23) —
                // pedido explícito del usuario a partir de un prompt-spec completo
                // ("GestiMoto — Rediseño de Home y flujo de pago"): pantalla
                // enteramente nueva, no reusa `MiVehiculoScreen`/`DOCUMENTS`.
                composable(NavRoutes.VEHICLE_HOME) {
                    val sessionManager = koinInject<SessionManager>()

                    // Usuario "invitado" (registrado sin placa/vehículo
                    // todavía, ver RegisterClientViewModel.submit) — pedido
                    // explícito del usuario (2026-08-25): al tocar "Mi
                    // Vehículo" (tarjeta del Home, pill tab inferior o
                    // retorno de pago — mismo único punto de entrada de
                    // siempre) ya no se le muestra GuestVehiclePromoScreen,
                    // se lo redirige directo a la página de Facebook de ADT
                    // Corporación para que se contacte por ahí. La pantalla
                    // interna queda sin usar (se deja el archivo, mismo
                    // criterio que el resto del código "inalcanzable" en
                    // este proyecto) por si se vuelve a necesitar. Un
                    // usuario con placa real sigue viendo "Mi Vehículo"
                    // completo, sin cambios.
                    if (sessionManager.isGuestUser()) {
                        LaunchedEffect(Unit) {
                            platformActions.openUrl(GUEST_VEHICLE_FACEBOOK_URL)
                            navController.popBackStack()
                        }
                        return@composable
                    }

                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val loan = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data

                    // "Cuenta autorizada"/"Atención al cliente" (2026-08-25):
                    // mismos datos de siempre (`loan.paymentAccounts`/
                    // `loan.contacts`, ya traídos por `loanVm` del service de
                    // préstamos) y el mismo mecanismo de bottom sheet que
                    // usaba `LoanScreen` — se completa acá el TODO que dejaba
                    // estos dos ítems del grid sin acción, reusando
                    // `PaymentBottomSheet`/`SupportBottomSheet` (rediseñados
                    // con la paleta Purple/Neutral de este hub en vez de la
                    // paleta Brand/emoji que tenían).
                    var showCuentaAutorizadaSheet by remember { mutableStateOf(false) }
                    var showAtencionClienteSheet by remember { mutableStateOf(false) }

                    com.adt.adtclient.feature.vehiclehome.presentation.VehicleHomeScreen(
                        loan = loan,
                        isLoading = loanState is com.adt.adtclient.core.ui.UiState.Loading,
                        // Pedido explícito del usuario (2026-08-24): esta pantalla ya
                        // no tiene AppHeader, solo un botón de volver — HOME queda
                        // justo debajo en el back stack (ver onMiVehiculoClick,
                        // popUpTo(HOME){saveState=true} sin inclusive), así que un
                        // popBackStack simple alcanza.
                        onBack = { navController.popBackStack() },
                        onPagarClick = {
                            try {
                                navController.navigate(NavRoutes.PAYMENT_FLOW)
                            } catch (_: IllegalArgumentException) { }
                        },
                        // Pagos realizados y próximos → NavRoutes.PAYMENT_HISTORY
                        // (2026-08-23, pedido explícito del usuario).
                        onVerPagosClick = {
                            try {
                                navController.navigate(NavRoutes.PAYMENT_HISTORY)
                            } catch (_: IllegalArgumentException) { }
                        },
                        onDocumentosClick = {
                            try { navController.navigate(NavRoutes.VEHICLE_DOCUMENTS) } catch (_: IllegalArgumentException) { }
                        },
                        // Papeletas ahora es su propio ítem del grid (2026-08-23,
                        // sacado de Documentos, pedido explícito del usuario).
                        onPapeletasClick = {
                            try { navController.navigate(NavRoutes.PAPELETAS) } catch (_: IllegalArgumentException) { }
                        },
                        onMantenimientoClick = {
                            try { navController.navigate(NavRoutes.MAINTENANCE) } catch (_: IllegalArgumentException) { }
                        },
                        onUbicacionClick = {
                            try { navController.navigate(NavRoutes.VEHICLE_TRACKING) } catch (_: IllegalArgumentException) { }
                        },
                        onCuentaAutorizadaClick = { showCuentaAutorizadaSheet = true },
                        onAtencionClienteClick = { showAtencionClienteSheet = true },
                        // Beneficios → NavRoutes.SERVICES_LIST (spec 3.13, 2026-08-23).
                        onBeneficiosClick = {
                            try { navController.navigate(NavRoutes.SERVICES_LIST) } catch (_: IllegalArgumentException) { }
                        }
                    )

                    if (showCuentaAutorizadaSheet && loan != null) {
                        com.adt.adtclient.feature.loan.presentation.payment.PaymentBottomSheet(
                            accounts = loan.paymentAccounts,
                            platformActions = platformActions,
                            onDismiss = { showCuentaAutorizadaSheet = false }
                        )
                    }

                    if (showAtencionClienteSheet && loan != null) {
                        com.adt.adtclient.feature.loan.presentation.support.SupportBottomSheet(
                            contacts = loan.contacts,
                            platformActions = platformActions,
                            onDismiss = { showAtencionClienteSheet = false }
                        )
                    }
                }

                // Pantalla de pago (spec 3.5) — selector Cuota actual/Adelantar/Atrasadas.
                composable(NavRoutes.PAYMENT_FLOW) {
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val sessionManager = koinInject<SessionManager>()
                    val loan = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data

                    if (loan == null) {
                        LoadingOverlay(isVisible = true, message = "CARGANDO...")
                    } else {
                        val paymentFlowVm = koinViewModel<com.adt.adtclient.feature.vehiclehome.presentation.PaymentFlowViewModel>()
                        com.adt.adtclient.feature.vehiclehome.presentation.PaymentFlowScreen(
                            loan = loan,
                            viewModel = paymentFlowVm,
                            customerName = sessionManager.getCustomerName(),
                            unreadCount = loan.unreadCount,
                            onNotificationsClick = navigateToNotifications,
                            onProfileClick = navigateToProfile,
                            onContinuar = { cuotas, total ->
                                pagoSeleccion = cuotas to total
                                try {
                                    navController.navigate(NavRoutes.ATTACH_VOUCHER)
                                } catch (_: IllegalArgumentException) { }
                            }
                        )
                    }
                }

                // Adjuntar voucher (spec 3.6) — reusa InstallmentRepository.registerPayment
                // (capa de datos, no pantalla) para reportar el pago.
                composable(NavRoutes.ATTACH_VOUCHER) {
                    val seleccion = pagoSeleccion
                    if (seleccion == null) {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    } else {
                        val loanVm = koinViewModel<LoanViewModel>()
                        val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                        val loan = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data
                        val sessionManager = koinInject<SessionManager>()
                        val platformActions = koinInject<PlatformActions>()

                        if (loan == null) {
                            LoadingOverlay(isVisible = true, message = "CARGANDO...")
                        } else {
                            val attachVoucherVm = koinViewModel<com.adt.adtclient.feature.vehiclehome.presentation.AttachVoucherViewModel>()
                            com.adt.adtclient.feature.vehiclehome.presentation.AttachVoucherScreen(
                                creditoId = loan.id,
                                montoTotal = seleccion.second,
                                currency = loan.currency,
                                cuotasSeleccionadas = seleccion.first,
                                paymentAccounts = loan.paymentAccounts,
                                platformActions = platformActions,
                                viewModel = attachVoucherVm,
                                customerName = sessionManager.getCustomerName(),
                                unreadCount = loan.unreadCount,
                                onNotificationsClick = navigateToNotifications,
                                onProfileClick = navigateToProfile,
                                onSuccess = {
                                    val vmState = attachVoucherVm.uiState.value
                                    pagoReporte = com.adt.adtclient.feature.vehiclehome.presentation.VoucherReportSummary(
                                        montoReportado = seleccion.second,
                                        currency = loan.currency,
                                        numeroOperacion = vmState.numeroOperacion,
                                        // TODO: formatear fecha/hora real (kotlinx-datetime) — no
                                        // hay confirmación de backend todavía para tomarla de ahí.
                                        fechaHora = "Ahora",
                                        cuotasReportadas = seleccion.first.map { it.installment.number },
                                        voucherImagePath = vmState.imagePath ?: ""
                                    )
                                    pagoSeleccion = null
                                    try {
                                        navController.navigate(NavRoutes.PAYMENT_UNDER_REVIEW) {
                                            popUpTo(NavRoutes.ATTACH_VOUCHER) { inclusive = true }
                                        }
                                    } catch (_: IllegalArgumentException) { }
                                }
                            )
                        }
                    }
                }

                // Voucher en revisión (spec 3.7) — pantalla final del flujo de pago.
                composable(NavRoutes.PAYMENT_UNDER_REVIEW) {
                    val reporte = pagoReporte
                    if (reporte == null) {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    } else {
                        com.adt.adtclient.feature.vehiclehome.presentation.PaymentUnderReviewScreen(
                            summary = reporte,
                            onVolverInicio = {
                                pagoReporte = null
                                try {
                                    navController.navigate(NavRoutes.VEHICLE_HOME) {
                                        popUpTo(NavRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                } catch (_: IllegalArgumentException) { }
                            }
                        )
                    }
                }

                // Historial/cronograma completo de cuotas — "Pagos realizados y
                // próximos" del CreditCard (2026-08-23, pedido explícito).
                composable(NavRoutes.PAYMENT_HISTORY) {
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val sessionManager = koinInject<SessionManager>()
                    val loan = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data

                    if (loan == null) {
                        LoadingOverlay(isVisible = true, message = "CARGANDO...")
                    } else {
                        com.adt.adtclient.feature.vehiclehome.presentation.PaymentHistoryScreen(
                            loan = loan,
                            customerName = sessionManager.getCustomerName(),
                            unreadCount = loan.unreadCount,
                            onNotificationsClick = navigateToNotifications,
                            onProfileClick = navigateToProfile
                        )
                    }
                }

                // Beneficios ("GestiMoto — Módulo de Beneficios", 2026-08-24)
                // — hub de beneficios (con filtro de categoría) + detalle.
                // Reemplaza a la entrega anterior de esta misma sesión
                // (ServicesListScreen/ServiceDetailScreen, modelo Servicio),
                // que queda orphaned.
                composable(NavRoutes.SERVICES_LIST) {
                    val beneficiosVm = koinViewModel<com.adt.adtclient.feature.vehiclehome.presentation.BeneficiosViewModel>()
                    val beneficiosState by beneficiosVm.uiState.collectAsStateWithLifecycle()
                    val categoriaSeleccionada by beneficiosVm.categoriaSeleccionada.collectAsStateWithLifecycle()

                    LaunchedEffect(Unit) { beneficiosVm.loadBeneficios() }

                    com.adt.adtclient.feature.vehiclehome.presentation.BenefitsHubScreen(
                        uiState = beneficiosState,
                        categoriaSeleccionada = categoriaSeleccionada,
                        onCategoriaSelected = beneficiosVm::onCategoriaSelected,
                        onBack = { navController.popBackStack() },
                        onBeneficioClick = { beneficio ->
                            selectedServicio = beneficio
                            navController.navigate(NavRoutes.SERVICE_DETAIL)
                        },
                        onRetry = { beneficiosVm.loadBeneficios() }
                    )
                }

                composable(NavRoutes.SERVICE_DETAIL) {
                    val beneficio = selectedServicio
                    if (beneficio == null) {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    } else {
                        val platformActions = koinInject<PlatformActions>()
                        com.adt.adtclient.feature.vehiclehome.presentation.BenefitDetailScreen(
                            beneficio = beneficio,
                            platformActions = platformActions,
                            onBack = { navController.popBackStack() }
                        )
                    }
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

                // Ubicación (spec 3.11) — VehicleTrackingScreen: bottom sheet
                // completo con detalle real de Traccar (ver comentario junto al
                // import de arriba).
                composable(NavRoutes.VEHICLE_TRACKING) {
                    val viewModel = koinViewModel<VehicleTrackingViewModel>()
                    VehicleTrackingScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                }

                // Documentos del vehículo (spec 3.8) — nueva pantalla, reusa
                // DocumentsViewModel/Document; DocumentsScreen vieja queda orphaned.
                composable(NavRoutes.VEHICLE_DOCUMENTS) {
                    val viewModel = koinViewModel<DocumentsViewModel>()
                    val docState by viewModel.uiState.collectAsStateWithLifecycle()
                    val platformActions = koinInject<PlatformActions>()
                    val sessionManager = koinInject<SessionManager>()
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

                    LaunchedEffect(Unit) { viewModel.loadDocuments() }
                    LaunchedEffect(Unit) {
                        viewModel.navigateToLogin.collectLatest {
                            navController.navigate(NavRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                        }
                    }

                    com.adt.adtclient.feature.vehiclehome.presentation.VehicleDocumentsScreen(
                        customerName = sessionManager.getCustomerName(),
                        unreadCount = unreadCount,
                        uiState = docState,
                        platformActions = platformActions,
                        onNotificationsClick = navigateToNotifications,
                        onProfileClick = navigateToProfile,
                        onRetry = { viewModel.loadDocuments() }
                    )
                }

                // Papeletas (spec 3.10) — nuevas pantallas, reusan
                // PapeletasViewModel/Papeleta/RegisterPapeletaRequest; las viejas
                // PapeletasScreen/CreatePapeletaScreen quedan orphaned.
                composable(NavRoutes.PAPELETAS) {
                    val viewModel = koinViewModel<PapeletasViewModel>()
                    val ticketsState by viewModel.uiState.collectAsStateWithLifecycle()
                    val sessionManager = koinInject<SessionManager>()
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

                    LaunchedEffect(Unit) { viewModel.loadPapeletas() }
                    LaunchedEffect(Unit) {
                        viewModel.navigateToLogin.collectLatest {
                            navController.navigate(NavRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                        }
                    }

                    com.adt.adtclient.feature.vehiclehome.presentation.TicketsListScreen(
                        customerName = sessionManager.getCustomerName(),
                        unreadCount = unreadCount,
                        uiState = ticketsState,
                        onNotificationsClick = navigateToNotifications,
                        onProfileClick = navigateToProfile,
                        onCreateClick = { navController.navigate(NavRoutes.CREATE_PAPELETA) },
                        onRetry = { viewModel.loadPapeletas() }
                    )
                }

                composable(NavRoutes.CREATE_PAPELETA) {
                    val viewModel = koinViewModel<PapeletasViewModel>()
                    val platformActions = koinInject<PlatformActions>()
                    val sessionManager = koinInject<SessionManager>()
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

                    com.adt.adtclient.feature.vehiclehome.presentation.CreateTicketScreen(
                        vehicleId = sessionManager.getVehicleId() ?: 0L,
                        platformActions = platformActions,
                        customerName = sessionManager.getCustomerName(),
                        unreadCount = unreadCount,
                        onNotificationsClick = navigateToNotifications,
                        onProfileClick = navigateToProfile,
                        registerPapeleta = { req, onSuccess, onError -> viewModel.registerPapeleta(req, onSuccess, onError) },
                        onVolverAlHistorial = { navController.popBackStack() }
                    )
                }

                // Mantenimiento (spec 3.9) — nuevas pantallas, reusan
                // MaintenanceViewModel/MaintenanceLine/CreateMaintenanceRequest;
                // las viejas MaintenanceScreen/CreateMaintenanceScreen quedan
                // orphaned.
                composable(NavRoutes.MAINTENANCE) {
                    val maintenanceVm = koinViewModel<com.adt.adtclient.feature.maintenance.presentation.MaintenanceViewModel>()
                    val maintenanceState by maintenanceVm.uiState.collectAsStateWithLifecycle()
                    val sessionManager = koinInject<SessionManager>()
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

                    LaunchedEffect(Unit) { maintenanceVm.loadMaintenanceLines() }
                    LaunchedEffect(Unit) {
                        maintenanceVm.navigateToLogin.collectLatest {
                            navController.navigate(NavRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                        }
                    }

                    com.adt.adtclient.feature.vehiclehome.presentation.MaintenanceListScreen(
                        customerName = sessionManager.getCustomerName(),
                        unreadCount = unreadCount,
                        uiState = maintenanceState,
                        onNotificationsClick = navigateToNotifications,
                        onProfileClick = navigateToProfile,
                        onCreateClick = {
                            try {
                                navController.navigate(NavRoutes.CREATE_MAINTENANCE) { launchSingleTop = true }
                            } catch (_: IllegalArgumentException) { }
                        },
                        onRetry = { maintenanceVm.loadMaintenanceLines() }
                    )
                }

                composable(NavRoutes.CREATE_MAINTENANCE) {
                    val maintenanceVm = koinViewModel<com.adt.adtclient.feature.maintenance.presentation.MaintenanceViewModel>()
                    val platformActions = koinInject<PlatformActions>()
                    val sessionManager = koinInject<SessionManager>()
                    val loanVm = koinViewModel<LoanViewModel>()
                    val loanState by loanVm.uiState.collectAsStateWithLifecycle()
                    val unreadCount = (loanState as? com.adt.adtclient.core.ui.UiState.Success)?.data?.unreadCount ?: 0

                    com.adt.adtclient.feature.vehiclehome.presentation.CreateMaintenanceScreen(
                        vehicleId = sessionManager.getVehicleId() ?: 0L,
                        platformActions = platformActions,
                        customerName = sessionManager.getCustomerName(),
                        unreadCount = unreadCount,
                        onNotificationsClick = navigateToNotifications,
                        onProfileClick = navigateToProfile,
                        createMaintenance = { req, onSuccess, onError -> maintenanceVm.createMaintenance(req, onSuccess, onError) },
                        onVolverAlHistorial = { navController.popBackStack() }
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
                    val productId = backStackEntry.arguments?.read { getInt("productId") } ?: 0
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
                    val reglaId = backStackEntry.arguments?.read { getInt("reglaId") }?.takeIf { it >= 0 }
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

                composable(NavRoutes.INCIDENT_REPORT_CAPTURE) {
                    val platformActions = koinInject<PlatformActions>()
                    CapturarEvidenciaScreen(
                        platformActions = platformActions,
                        onClose = {
                            // Mismo patrón que onTabSelected más abajo (PillTabBar) —
                            // popUpTo ancla en HOME para "salir" del tab sin dejar
                            // rastro en el back stack.
                            try {
                                navController.navigate(NavRoutes.HOME) {
                                    popUpTo(NavRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            } catch (_: IllegalArgumentException) { }
                        },
                        onVerHistorial = { navController.navigate(NavRoutes.INCIDENT_REPORTS) },
                        onEvidenciaCapturada = { tipo, path ->
                            evidenciaCapturada = tipo to path
                            navController.navigate(NavRoutes.INCIDENT_REPORT_CREATE)
                        }
                    )
                }

                composable(NavRoutes.INCIDENT_REPORTS) {
                    val viewModel = koinViewModel<IncidentReportsFeedViewModel>()
                    IncidentReportListScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onCreateReport = { navController.navigate(NavRoutes.INCIDENT_REPORT_CAPTURE) },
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
                    // Ya no depende de una categoría preseleccionada (ver
                    // CreateIncidentReportScreen/CategoriaSection) — se elige dentro
                    // del propio formulario. evidenciaCapturada es opcional: viene
                    // seteado cuando se llega desde CapturarEvidenciaScreen, null si
                    // por algún motivo se entra directo (queda el formulario vacío).
                    val viewModel = koinViewModel<CreateIncidentReportViewModel>()
                    CreateIncidentReportScreen(
                        viewModel = viewModel,
                        evidenciaInicial = evidenciaCapturada,
                        onBack = { navController.popBackStack() },
                        onSubmitted = {
                            evidenciaCapturada = null
                            // Va al feed de todos los reportes (INCIDENT_REPORTS), no de
                            // vuelta a la cámara (INCIDENT_REPORT_CAPTURE) — a pedido
                            // explícito del usuario: después de enviar, quiere ver la
                            // sección donde aparecen todos los reportes, no quedar listo
                            // para capturar otro. popUpTo ancla en HOME (siempre está en
                            // el back stack — un popUpTo cuyo destino NO está en el stack,
                            // p. ej. tras una recreación de proceso al volver de la
                            // cámara/grabadora del picker, puede vaciar todo hasta SPLASH,
                            // que redirige automáticamente a HOME por tener sesión activa
                            // — eso es lo que se veía como "me manda a la vista de
                            // cuentas").
                            //
                            // A DIFERENCIA del patrón que usa el PillTabBar para cambiar de
                            // tab (ver onTabSelected más abajo), acá NO se usa
                            // `saveState = true` / `restoreState = true` — bug encontrado
                            // 2026-08-24: como este popUpTo(HOME) pop-ea de una sola vez
                            // TANTO INCIDENT_REPORT_CAPTURE COMO INCIDENT_REPORT_CREATE (la
                            // cámara y el formulario, en ese orden en el stack),
                            // `saveState = true` guardaba esa secuencia completa como "el
                            // estado del tab Reportes" — la próxima vez que el usuario
                            // volvía a tocar el tab "Seguridad"/Reportes,
                            // `restoreState = true` en el `onTabSelected` de más abajo
                            // restauraba esa secuencia entera, aterrizando de vuelta en el
                            // formulario de registro (con su loading inicial de
                            // categorías) en vez de la cámara — justo lo que se reportó
                            // como "ilógico". Sin `saveState`, este pop simplemente
                            // descarta CAPTURE+CREATE (no hay nada que valga la pena
                            // retomar después de un envío exitoso), así que la próxima
                            // visita al tab siempre arranca fresca en la cámara.
                            try {
                                navController.navigate(NavRoutes.INCIDENT_REPORTS) {
                                    popUpTo(NavRoutes.HOME)
                                    launchSingleTop = true
                                }
                            } catch (_: IllegalArgumentException) { }
                        }
                    )
                }

                }

                if (showBottomBar) {
                    // Este bloque quedó inalcanzable (`mainScreens` vacía, ver más
                    // arriba) — se deja el componente/wiring intacto, sin borrar,
                    // por si una pantalla futura vuelve a necesitar el bottom nav.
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