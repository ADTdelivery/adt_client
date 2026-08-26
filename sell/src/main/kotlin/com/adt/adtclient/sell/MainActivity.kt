package com.adt.adtclient.sell

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.adt.adtclient.sell.di.ServiceLocator
import com.adt.adtclient.sell.presentation.home.HomeScreen
import com.adt.adtclient.sell.presentation.login.LoginScreen
import com.adt.adtclient.sell.presentation.partner.CreatePartnerScreen
import com.adt.adtclient.sell.presentation.selectclient.SelectClientScreen
import com.adt.adtclient.sell.presentation.vehicle.SelectVehicleScreen
import com.adt.adtclient.sell.presentation.updatepartner.UpdatePartnerScreen
import com.adt.adtclient.sell.presentation.loansummary.LoanSummaryScreen
import com.adt.adtclient.sell.presentation.filerequirements.FileRequirementsScreen
import com.adt.adtclient.sell.presentation.loantracking.LoanTrackingScreen
import com.adt.adtclient.sell.presentation.expedientedetails.ExpedienteDetailsScreen
import com.adt.adtclient.sell.presentation.editexpediente.EditExpedienteScreen
import com.adt.adtclient.sell.presentation.finaldelivery.FinalDeliveryScreen
import com.adt.adtclient.sell.presentation.customers.CustomersScreen
import com.adt.adtclient.sell.presentation.customerprofile.CustomerProfileScreen
import com.adt.adtclient.sell.presentation.domiciliovivienda.DomicilioViviendaScreen
import com.adt.adtclient.sell.presentation.expedientesentinel.ExpedienteSentinelScreen
import com.adt.adtclient.sell.presentation.identity.IdentityDocumentScreen
import com.adt.adtclient.sell.presentation.incomeoccupation.IncomeOccupationScreen
import com.adt.adtclient.sell.presentation.referencias.ReferenciasScreen
import com.adt.adtclient.sell.presentation.drivinglicense.DrivingLicenseScreen
import com.adt.adtclient.sell.presentation.recibo.ReciboScreen
import com.adt.adtclient.sell.presentation.sentinel.HomeSentinel
import com.adt.adtclient.sell.presentation.sentinel.SentinelReportResultScreen
import com.adt.adtclient.sell.presentation.sentinel.SentinelNoReportScreen
import com.adt.adtclient.sell.presentation.sentinel.RegisterSentinelReportScreen
import com.adt.adtclient.sell.presentation.sentinel.SentinelRegistrationSuccessScreen
import com.adt.adtclient.sell.ui.theme.AdtcorporationTheme
import com.adt.adtclient.sell.utils.NotificationHelper
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch

// Screen navigation states
sealed class Screen {
    object Login : Screen()

    // Main tabs with persistent bottom navigation
    sealed class MainTab : Screen() {
        object Home : MainTab()
        data class Expedientes(val asesoraId: Int) : MainTab()
        object Clientes : MainTab()
        object Perfil : MainTab()
    }

    // Secondary screens (without bottom nav)
    object Sentinel : Screen()
    data class SentinelReportResult(val report: com.adt.adtclient.sell.data.model.SentinelReportData) : Screen()
    object SentinelNoReport : Screen()
    data class RegisterSentinelReport(val documentNumber: String = "") : Screen()
    data class SentinelRegistrationSuccess(val recordId: Int, val validUntil: String = "") : Screen()
    data class CustomerProfile(val partnerId: Int) : Screen()
    object CreatePartner : Screen()
    data class CreatePartnerForFile(val isFromNewFile: Boolean = true) : Screen()
    object SelectClient : Screen()
    data class UpdatePartner(
        val partner: com.adt.adtclient.sell.domain.model.PartnerSearchResult,
        val fromExpedienteId: Int? = null
    ) : Screen()
    data class ExpedienteDetails(val expedienteId: Int) : Screen()
    data class EditExpediente(val expedienteId: Int, val asesoraId: Int) : Screen()
    data class FinalDelivery(val expedienteId: Int) : Screen()
    data class IdentityDocument(val expedienteId: Int, val asesoraId: Int) : Screen()
    data class DrivingLicense(val expedienteId: Int, val asesoraId: Int) : Screen()
    data class Recibo(val expedienteId: Int, val asesoraId: Int) : Screen()
    data class ExpedienteSentinel(val expedienteId: Int, val asesoraId: Int) : Screen()
    data class IncomeOccupation(val expedienteId: Int, val asesoraId: Int) : Screen()
    data class DomicilioVivienda(val expedienteId: Int, val asesoraId: Int) : Screen()
    data class Referencias(val expedienteId: Int, val asesoraId: Int) : Screen()
    data class SelectVehicle(
        val partnerId: Int,
        val partnerName: String = "",
        val nationality: String? = null,
        val occupation: String? = null,
        val asesoraId: Int
    ) : Screen()
    data class LoanSummary(
        val partnerId: Int,
        val partnerName: String,
        val vehicleId: Int,
        val nationality: String? = null,
        val occupation: String? = null,
        val asesoraId: Int
    ) : Screen()
    data class FileRequirements(
        val partnerId: Int,
        val partnerName: String,
        val vehicleId: Int,
        val nationality: String?,
        val occupation: String?,
        val asesoraId: Int
    ) : Screen()
}

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    // Estado observable para el intent - se actualiza cuando llega un nuevo intent
    private val currentIntentState = mutableStateOf<Intent?>(null)

    // Estado de sesión a nivel de Activity: se necesita ya inicializado antes de
    // setContent, porque handleLogout() (usado por ServiceLocator.init) lo referencia.
    private val loggedInUserState = mutableStateOf<com.adt.adtclient.sell.domain.model.LoginResult?>(null)
    private val currentScreenState = mutableStateOf<Screen>(Screen.Login)

    private fun handleLogout() {
        runOnUiThread {
            ServiceLocator.getTokenManager().clearAll()
            NotificationHelper.clearAllSessionData(this)
            loggedInUserState.value = null
            currentScreenState.value = Screen.Login
        }
    }

    // Launcher para solicitar permiso de notificaciones (Android 13+)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d(TAG, "Permiso de notificaciones otorgado")
            initializeFCM()
        } else {
            Log.d(TAG, "Permiso de notificaciones denegado")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Debe inicializarse ANTES de requestNotificationPermission(): si el permiso
        // ya estaba concedido, initializeFCM() -> sendFcmTokenToServer() llama a
        // ServiceLocator.getTokenManager() de forma síncrona, y necesita que
        // tokenManager ya exista (ver ServiceLocator.kt).
        ServiceLocator.init(this, ::handleLogout)

        // Solicitar permiso de notificaciones
        requestNotificationPermission()

        // Guardar el intent inicial
        currentIntentState.value = intent

        setContent {
            AdtcorporationTheme {
                // Estado para manejar la navegación desde notificaciones
                val pendingNavigation = remember { mutableStateOf<Pair<String?, Boolean>?>(null) }

                // Observar cambios en el intent (tanto inicial como nuevos intents)
                val currentIntent = currentIntentState.value
                LaunchedEffect(currentIntent) {
                    currentIntent?.extras?.let { extras ->
                        val navigateTo = extras.getString("navigate_to")
                        val showActiveTab = extras.getBoolean("show_active_tab", true)

                        if (navigateTo == "loan_tracking") {
                            pendingNavigation.value = Pair(navigateTo, showActiveTab)
                        }
                    }
                }

                // Check for existing token and restore session
                val tokenManager = ServiceLocator.getTokenManager()
                if (loggedInUserState.value == null && tokenManager.hasValidToken()) {
                    val userId = tokenManager.getUserId()
                    val userName = tokenManager.getUserName()
                    val userLogin = tokenManager.getUserLogin()
                    val token = tokenManager.getToken()
                    val expiry = tokenManager.getTokenExpiry()

                    if (userId != -1 && userName != null && userLogin != null && token != null && expiry != null) {
                        loggedInUserState.value = com.adt.adtclient.sell.domain.model.LoginResult(
                            uid = userId,
                            name = userName,
                            token = token,
                            expiry = expiry,
                            login = userLogin
                        )
                        currentScreenState.value = Screen.MainTab.Home
                    }
                }

                // Manejar navegación desde notificaciones
                val pendingNav = pendingNavigation.value
                val loggedUser = loggedInUserState.value
                LaunchedEffect(pendingNav, loggedUser) {
                    if (pendingNav != null && loggedUser != null) {
                        val (navigateTo, showActiveTab) = pendingNav
                        if (navigateTo == "loan_tracking") {
                            currentScreenState.value = Screen.MainTab.Expedientes(asesoraId = loggedUser.uid)
                            getSharedPreferences("adt_prefs", Context.MODE_PRIVATE)
                                .edit()
                                .putBoolean("show_active_tab", showActiveTab)
                                .apply()
                            pendingNavigation.value = null
                        }
                    }
                }

                val currentUser = loggedInUserState.value
                val currentScreen = currentScreenState.value

                // Determinar si mostrar bottom navigation
                val showBottomNav = currentUser != null && currentScreen is Screen.MainTab

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomNav && currentUser != null) {
                            BottomNavigationBar(
                                currentScreen = currentScreen as Screen.MainTab,
                                asesoraId = currentUser.uid,
                                onNavigate = { tab ->
                                    currentScreenState.value = tab
                                }
                            )
                        }
                    },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (val screen = currentScreen) {
                            is Screen.Login -> {
                                if (currentUser == null) {
                                    val vm = ServiceLocator.provideLoginViewModel()
                                    LoginScreen(viewModel = vm, onLoginSuccess = { user ->
                                        loggedInUserState.value = user
                                        currentScreenState.value = Screen.MainTab.Home
                                        lifecycleScope.launch { sendFcmTokenToServer() }
                                    })
                                } else {
                                    currentScreenState.value = Screen.MainTab.Home
                                }
                            }

                            is Screen.MainTab.Home -> {
                                if (currentUser != null) {
                                    HomeScreen(
                                        user = currentUser,
                                        onLogout = {
                                            ServiceLocator.getTokenManager().clearAll()
                                            NotificationHelper.clearAllSessionData(this@MainActivity)
                                            loggedInUserState.value = null
                                            currentScreenState.value = Screen.Login
                                        },
                                        onNewClientClick = { currentScreenState.value = Screen.CreatePartner },
                                        onNewFileClick = { currentScreenState.value = Screen.SelectClient },
                                        onFilesClick = { currentScreenState.value = Screen.MainTab.Expedientes(currentUser.uid) },
                                        onExpedienteClick = { expedienteId -> currentScreenState.value = Screen.ExpedienteDetails(expedienteId) },
                                        onCustomersClick = { currentScreenState.value = Screen.MainTab.Clientes },
                                        onSentinelClick = { currentScreenState.value = Screen.Sentinel }
                                    )
                                }
                            }

                            is Screen.MainTab.Expedientes -> {
                                LoanTrackingScreen(
                                    asesoraId = screen.asesoraId,
//                                    onBack = { currentScreenState.value = Screen.MainTab.Home },
                                    onExpedienteClick = { expedienteId -> currentScreenState.value = Screen.ExpedienteDetails(expedienteId) }
                                )
                            }

                            is Screen.MainTab.Clientes -> {
                                CustomersScreen(
                                    onBack = { currentScreenState.value = Screen.MainTab.Home },
                                    onCustomerClick = { customer -> currentScreenState.value = Screen.CustomerProfile(customer.id) }
                                )
                            }

                            is Screen.MainTab.Perfil -> {
                                if (currentUser != null) {
                                    com.adt.adtclient.sell.presentation.profile.ProfileScreen(
                                        user = currentUser,
                                        onLogout = {
                                            ServiceLocator.getTokenManager().clearAll()
                                            NotificationHelper.clearAllSessionData(this@MainActivity)
                                            loggedInUserState.value = null
                                            currentScreenState.value = Screen.Login
                                        }
                                    )
                                }
                            }

                            is Screen.Sentinel -> {
                                val vm = ServiceLocator.provideHomeSentinelViewModel()
                                HomeSentinel(
                                    viewModel = vm,
                                    onBackClick = { currentScreenState.value = Screen.MainTab.Home },
                                    onReportFound = { report -> currentScreenState.value = Screen.SentinelReportResult(report) },
                                    onNoReportFound = { currentScreenState.value = Screen.SentinelNoReport }
                                )
                            }

                            is Screen.SentinelReportResult -> {
                                SentinelReportResultScreen(
                                    report = screen.report,
                                    onBackClick = { currentScreenState.value = Screen.Sentinel },
                                    onSearchAgain = { currentScreenState.value = Screen.Sentinel }
                                )
                            }

                            is Screen.SentinelNoReport -> {
                                SentinelNoReportScreen(
                                    onBackToSearch = { currentScreenState.value = Screen.Sentinel },
                                    onRegisterNew = { currentScreenState.value = Screen.RegisterSentinelReport() }
                                )
                            }

                            is Screen.RegisterSentinelReport -> {
                                val vm = remember { ServiceLocator.provideRegisterSentinelReportViewModel() }
                                RegisterSentinelReportScreen(
                                    documentNumber = screen.documentNumber,
                                    viewModel = vm,
                                    onBackClick = { currentScreenState.value = Screen.SentinelNoReport },
                                    onReportSaved = { recordId, validUntil ->
                                        currentScreenState.value = Screen.SentinelRegistrationSuccess(recordId, validUntil)
                                    }
                                )
                            }

                            is Screen.SentinelRegistrationSuccess -> {
                                SentinelRegistrationSuccessScreen(
                                    recordId = screen.recordId,
                                    validUntil = screen.validUntil,
                                    onBackClick = { currentScreenState.value = Screen.Sentinel },
                                    onViewReport = { currentScreenState.value = Screen.Sentinel },
                                    onNewSearch = { currentScreenState.value = Screen.Sentinel },
                                    onReturnToDashboard = { currentScreenState.value = Screen.MainTab.Home }
                                )
                            }

                            is Screen.CustomerProfile -> {
                                CustomerProfileScreen(
                                    partnerId = screen.partnerId,
                                    onBack = { currentScreenState.value = Screen.MainTab.Clientes }
                                )
                            }

                            is Screen.CreatePartner -> {
                                val vm = ServiceLocator.provideCreatePartnerViewModel(currentUser?.uid ?: 0)
                                CreatePartnerScreen(
                                    viewModel = vm,
                                    onBack = { currentScreenState.value = Screen.MainTab.Home },
                                    onPartnerCreated = { currentScreenState.value = Screen.MainTab.Home },
                                    isFromNewFile = false
                                )
                            }

                            is Screen.CreatePartnerForFile -> {
                                val vm = ServiceLocator.provideCreatePartnerViewModel(currentUser?.uid ?: 0)
                                CreatePartnerScreen(
                                    viewModel = vm,
                                    onBack = { currentScreenState.value = Screen.SelectClient },
                                    onPartnerCreated = { currentScreenState.value = Screen.SelectClient },
                                    isFromNewFile = true,
                                    onPartnerCreatedForFile = { partnerId, partnerName, nationality, occupation ->
                                        currentScreenState.value = Screen.SelectVehicle(partnerId, partnerName, nationality, occupation, currentUser?.uid ?: 0)
                                    }
                                )
                            }

                            is Screen.SelectClient -> {
                                val vm = ServiceLocator.provideSelectClientViewModel()
                                SelectClientScreen(
                                    viewModel = vm,
                                    onClose = { currentScreenState.value = Screen.MainTab.Home },
                                    onClientSelected = { partner ->
                                        currentScreenState.value = Screen.SelectVehicle(partner.id, partner.name ?: "", partner.nationality, partner.occupation, currentUser?.uid ?: 0)
                                    },
                                    onNewClientClick = { currentScreenState.value = Screen.CreatePartnerForFile() },
                                    onClientNeedsUpdate = { partner -> currentScreenState.value = Screen.UpdatePartner(partner) }
                                )
                            }

                            is Screen.UpdatePartner -> {
                                val vm = ServiceLocator.provideUpdatePartnerViewModel(currentUser?.uid ?: 0, screen.partner)
                                UpdatePartnerScreen(
                                    viewModel = vm,
                                    onBack = { 
                                        if (screen.fromExpedienteId != null) {
                                            currentScreenState.value = Screen.ExpedienteDetails(screen.fromExpedienteId)
                                        } else {
                                            currentScreenState.value = Screen.SelectClient
                                        }
                                    },
                                    onPartnerUpdated = { partnerId, partnerName, nationality, occupation ->
                                        if (screen.fromExpedienteId != null) {
                                            // Permanecer en la pantalla para mostrar mensaje de éxito, 
                                            // o navegar de regreso después de un tiempo si se desea.
                                            // Por ahora, el ViewModel ya maneja el successMessage.
                                        } else {
                                            currentScreenState.value = Screen.SelectVehicle(partnerId, partnerName, nationality, occupation, currentUser?.uid ?: 0)
                                        }
                                    }
                                )
                            }

                            is Screen.ExpedienteDetails -> {
                                if (currentUser != null) {
                                    ExpedienteDetailsScreen(
                                        expedienteId = screen.expedienteId,
                                        asesoraId = currentUser.uid,
                                        onBack = { currentScreenState.value = Screen.MainTab.Expedientes(currentUser.uid) },
                                        onEditClient = { partner ->
                                            currentScreenState.value = Screen.UpdatePartner(partner, fromExpedienteId = screen.expedienteId)
                                        },
                                        onEditExpediente = { partnerId, _, partnerName, vehicleId, nationality, occupation ->
                                            currentScreenState.value = Screen.EditExpediente(expedienteId = screen.expedienteId, asesoraId = currentUser.uid)
                                        },
                                        onIdentityDocument = { expedienteId ->
                                            currentScreenState.value = Screen.IdentityDocument(expedienteId, currentUser.uid)
                                        },
                                        onDrivingLicense = { expedienteId ->
                                            currentScreenState.value = Screen.DrivingLicense(expedienteId, currentUser.uid)
                                        },
                                        onRecibo = { expedienteId ->
                                            currentScreenState.value = Screen.Recibo(expedienteId, currentUser.uid)
                                        },
                                        onSentinel = { expedienteId ->
                                            currentScreenState.value = Screen.ExpedienteSentinel(expedienteId, currentUser.uid)
                                        },
                                        onIncomeOccupation = { expedienteId ->
                                            currentScreenState.value = Screen.IncomeOccupation(expedienteId, currentUser.uid)
                                        },
                                        onDomicilioVivienda = { expedienteId ->
                                            currentScreenState.value = Screen.DomicilioVivienda(expedienteId, currentUser.uid)
                                        },
                                        onReferencias = { expedienteId ->
                                            currentScreenState.value = Screen.Referencias(expedienteId, currentUser.uid)
                                        },
                                        onFinalDelivery = { expedienteId -> currentScreenState.value = Screen.FinalDelivery(expedienteId) }
                                    )
                                }
                            }

                            is Screen.EditExpediente -> {
                                if (currentUser != null) {
                                    EditExpedienteScreen(
                                        expedienteId = screen.expedienteId,
                                        asesoraId = screen.asesoraId,
                                        onBack = { currentScreenState.value = Screen.ExpedienteDetails(screen.expedienteId) }
                                    )
                                }
                            }

                            is Screen.FinalDelivery -> {
                                FinalDeliveryScreen(
                                    expedienteId = screen.expedienteId,
                                    onBack = { if (currentUser != null) currentScreenState.value = Screen.MainTab.Expedientes(currentUser.uid) }
                                )
                            }

                            is Screen.IdentityDocument -> {
                                val vm = remember(screen.expedienteId) {
                                    ServiceLocator.provideIdentityDocumentViewModel(screen.expedienteId, screen.asesoraId)
                                }
                                IdentityDocumentScreen(
                                    viewModel = vm,
                                    onBack = { currentScreenState.value = Screen.ExpedienteDetails(screen.expedienteId) }
                                )
                            }

                            is Screen.DrivingLicense -> {
                                val vm = remember(screen.expedienteId) {
                                    ServiceLocator.provideDrivingLicenseViewModel(screen.expedienteId, screen.asesoraId)
                                }
                                DrivingLicenseScreen(
                                    viewModel = vm,
                                    onBack = { currentScreenState.value = Screen.ExpedienteDetails(screen.expedienteId) }
                                )
                            }

                            is Screen.Recibo -> {
                                val vm = remember(screen.expedienteId) {
                                    ServiceLocator.provideReciboViewModel(screen.expedienteId, screen.asesoraId)
                                }
                                ReciboScreen(
                                    viewModel = vm,
                                    onBack = { currentScreenState.value = Screen.ExpedienteDetails(screen.expedienteId) }
                                )
                            }

                            is Screen.ExpedienteSentinel -> {
                                val vm = remember(screen.expedienteId) {
                                    ServiceLocator.provideExpedienteSentinelViewModel(screen.expedienteId, screen.asesoraId)
                                }
                                ExpedienteSentinelScreen(
                                    viewModel = vm,
                                    onBack = { currentScreenState.value = Screen.ExpedienteDetails(screen.expedienteId) }
                                )
                            }

                            is Screen.IncomeOccupation -> {
                                val vm = remember(screen.expedienteId) {
                                    ServiceLocator.provideIncomeOccupationViewModel(screen.expedienteId, screen.asesoraId)
                                }
                                IncomeOccupationScreen(
                                    viewModel = vm,
                                    onBack = { currentScreenState.value = Screen.ExpedienteDetails(screen.expedienteId) }
                                )
                            }

                            is Screen.DomicilioVivienda -> {
                                val vm = remember(screen.expedienteId) {
                                    ServiceLocator.provideDomicilioViviendaViewModel(screen.expedienteId, screen.asesoraId)
                                }
                                DomicilioViviendaScreen(
                                    viewModel = vm,
                                    onBack = { currentScreenState.value = Screen.ExpedienteDetails(screen.expedienteId) }
                                )
                            }

                            is Screen.Referencias -> {
                                val vm = remember(screen.expedienteId) {
                                    ServiceLocator.provideReferenciasViewModel(screen.expedienteId, screen.asesoraId)
                                }
                                ReferenciasScreen(
                                    viewModel = vm,
                                    onBack = { currentScreenState.value = Screen.ExpedienteDetails(screen.expedienteId) }
                                )
                            }

                            is Screen.SelectVehicle -> {
                                SelectVehicleScreen(
                                    partnerId = screen.partnerId,
                                    partnerName = screen.partnerName,
                                    asesoraId = screen.asesoraId,
                                    onBack = { currentScreenState.value = Screen.SelectClient },
                                    onExpedienteCreated = { expedienteId ->
                                        currentScreenState.value = Screen.ExpedienteDetails(expedienteId)
                                    }
                                )
                            }

                            is Screen.LoanSummary -> {
                                LoanSummaryScreen(
                                    partnerId = screen.partnerId,
                                    partnerName = screen.partnerName,
                                    vehicleId = screen.vehicleId,
                                    onBack = { currentScreenState.value = Screen.SelectVehicle(screen.partnerId, screen.partnerName, screen.nationality, screen.occupation, screen.asesoraId) },
                                    onProceedToDocuments = { currentScreenState.value = Screen.FileRequirements(screen.partnerId, screen.partnerName, screen.vehicleId, screen.nationality, screen.occupation, screen.asesoraId) }
                                )
                            }

                            is Screen.FileRequirements -> {
                                FileRequirementsScreen(
                                    partnerId = screen.partnerId,
                                    partnerName = screen.partnerName,
                                    vehicleId = screen.vehicleId,
                                    nationality = screen.nationality,
                                    occupation = screen.occupation,
                                    asesoraId = screen.asesoraId,
                                    onBack = { currentScreenState.value = Screen.LoanSummary(screen.partnerId, screen.partnerName, screen.vehicleId, screen.nationality, screen.occupation, screen.asesoraId) },
                                    onContinueToStep2 = { currentScreenState.value = Screen.MainTab.Home }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED -> initializeFCM()
                else -> requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else initializeFCM()
    }

    private fun initializeFCM() {
        lifecycleScope.launch {
            try {
                val token = NotificationHelper.getFcmToken()
                if (token != null) {
                    NotificationHelper.saveFcmToken(this@MainActivity, token)
                    sendFcmTokenToServer()
                    NotificationHelper.subscribeToTopic("all_users")
                }
            } catch (e: Exception) { Log.e(TAG, "Error FCM", e) }
        }
    }

    private suspend fun sendFcmTokenToServer() {
        try {
            if (ServiceLocator.getTokenManager().hasValidToken()) {
                ServiceLocator.provideUpdateFcmTokenUseCase().execute(this@MainActivity)
            }
        } catch (e: Exception) { Log.e(TAG, "Error token server", e) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        currentIntentState.value = intent
    }
}

@Composable
fun BottomNavigationBar(
    currentScreen: Screen.MainTab,
    asesoraId: Int,
    onNavigate: (Screen.MainTab) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
        color = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationTabItem(
                label = "Panel",
                icon = Icons.Default.Home,
                selected = currentScreen is Screen.MainTab.Home,
                onClick = { onNavigate(Screen.MainTab.Home) }
            )
            NavigationTabItem(
                label = "Expedientes",
                icon = Icons.Default.FolderOpen,
                selected = currentScreen is Screen.MainTab.Expedientes,
                onClick = { onNavigate(Screen.MainTab.Expedientes(asesoraId)) }
            )
            NavigationTabItem(
                label = "Clientes",
                icon = Icons.Default.Groups,
                selected = currentScreen is Screen.MainTab.Clientes,
                onClick = { onNavigate(Screen.MainTab.Clientes) }
            )
            NavigationTabItem(
                label = "Perfil",
                icon = Icons.Default.PersonOutline,
                selected = currentScreen is Screen.MainTab.Perfil,
                onClick = { onNavigate(Screen.MainTab.Perfil) }
            )
        }
    }
}

@Composable
fun NavigationTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (selected) Color(0xFF8B93FF) else Color.Transparent
    val contentColor = if (selected) Color(0xFF1A237E) else Color(0xFF49454F)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = label,
                color = contentColor,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BottomNavigationBarPreview() {
    AdtcorporationTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.BottomCenter
        ) {
            BottomNavigationBar(
                currentScreen = Screen.MainTab.Home,
                asesoraId = 1,
                onNavigate = {}
            )
        }
    }
}
