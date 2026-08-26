package com.adt.adtclient.feature.loan.presentation.home

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.deluxe
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.Brand400
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.ErrorLight
import com.adt.adtclient.core.ui.theme.NeutralBlack
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleDark
import com.adt.adtclient.core.ui.theme.PurpleDark900
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.SuccessLight
import com.adt.adtclient.core.ui.theme.WarningDark
import com.adt.adtclient.core.ui.theme.WarningLight
import com.adt.adtclient.domain.model.CapturaStatus
import com.adt.adtclient.domain.model.Customer
import com.adt.adtclient.domain.model.Installment
import com.adt.adtclient.domain.model.InstallmentStatus
import com.adt.adtclient.domain.model.LateFeeStatus
import com.adt.adtclient.domain.model.Loan
import com.adt.adtclient.domain.model.MaritalStatus
import com.adt.adtclient.domain.model.isFullyPaid
import com.adt.adtclient.feature.loan.presentation.components.InstallmentTable
import com.adt.adtclient.feature.loan.presentation.components.LoanProgressBar
import com.adt.adtclient.feature.loan.presentation.components.formatAmount
import com.adt.adtclient.feature.loan.presentation.payment.PaymentBottomSheet
import com.adt.adtclient.feature.loan.presentation.support.SupportBottomSheet
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

// ─────────────────────────────────────────────────────────────────────────────
// LoanScreen — entry point
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun LoanScreen(
    viewModel: LoanViewModel,
    platformActions: PlatformActions,
    customerName: String,
    onNavigateToLogin: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onOpenUpload: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val capturaStatus by viewModel.capturaStatus.collectAsStateWithLifecycle()

    // Token expired → navigate to login
    LaunchedEffect(Unit) {
        viewModel.navigateToLogin.collectLatest {
            onNavigateToLogin()
        }
    }

    // isRefreshing is derived directly from uiState so the overlay and the
    // pull indicator always stay in sync with the ViewModel
    val isRefreshing = uiState is UiState.Loading

    // The captura alert is shown once per active capture. Keyed by the
    // current capture's id so a new capture (different id) re-triggers it.
    var dismissedCaptureId by remember { mutableStateOf<Int?>(null) }
    val activeCaptura = capturaStatus?.takeIf { it.isInCaptura }
    val showCapturaAlert = activeCaptura != null && activeCaptura.currentCapture?.id != dismissedCaptureId

    when (val state = uiState) {
        is UiState.Loading -> {
            // While doing the INITIAL load (not a pull-refresh) we still show
            // a full-screen skeleton/loading indicator from a previous render,
            // or the blocking overlay inside LoanContent handles it.
            // If there is no previous data to show yet, render this:
            LoadingOverlay(isVisible = true, message = "CARGANDO PRÉSTAMO")
        }

        is UiState.Error -> {
            ErrorFullScreen(
                title = "Error al cargar",
                message = state.message,
                onRetry = { viewModel.loadLoan() }
            )
        }

        is UiState.Success -> {
            if (showCapturaAlert && activeCaptura != null) {
                CapturaAlertFullScreen(
                    captura = activeCaptura,
                    onContinue = { dismissedCaptureId = activeCaptura.currentCapture?.id }
                )
            } else {
                LoanContent(
                    loan = state.data,
                    capturaStatus = capturaStatus,
                    platformActions = platformActions,
                    customerName = customerName,
                    onNavigateToNotifications = onNavigateToNotifications,
                    onNavigateToProfile = onNavigateToProfile,
                    onRetry = { viewModel.loadLoan() },
                    isRefreshing = isRefreshing,
                    onOpenUpload = onOpenUpload
                )
            }
        }

        is UiState.Idle -> { /* Should not happen */ }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// LoanContent
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoanContent(
    loan: Loan,
    capturaStatus: CapturaStatus? = null,
    platformActions: PlatformActions,
    customerName: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onRetry: () -> Unit,
    isRefreshing: Boolean,
    onOpenUpload: () -> Unit
) {
    val scrollState = rememberScrollState()
    var showPaymentSheet by remember { mutableStateOf(false) }
    var showSupportSheet by remember { mutableStateOf(false) }

    // Material3 pull-to-refresh state
    val pullRefreshState = rememberPullToRefreshState()

    // Wrap everything in a Box so we can layer the blocking overlay on top
    Box(modifier = Modifier.fillMaxSize()) {

        // ── PULL-TO-REFRESH CONTAINER ──────────────────────────────────────
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                platformActions.showToast("Refrescando datos...")
                onRetry()
            },
            state = pullRefreshState,
            modifier = Modifier.fillMaxSize(),
            indicator = {
                // The default Material3 animated indicator placed at the top center
                PullToRefreshDefaults.Indicator(
                    state = pullRefreshState,
                    isRefreshing = isRefreshing,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
            // ── SCROLLABLE CONTENT ─────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NeutralWhite)
                    .verticalScroll(scrollState)
            ) {

                // ── MOTO CARD ──────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(PurpleDark, PurpleDark900)
                            )
                        )
                        .padding(0.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        AppHeader(
                            customerName = customerName,
                            onNotificationsClick = onNavigateToNotifications,
                            onProfileClick = onNavigateToProfile,
                            unreadCount = loan.unreadCount
                        )

                        Image(
                            painter = painterResource(Res.drawable.deluxe),
                            contentDescription = "Moto",
                            modifier = Modifier.size(90.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = loan.plate,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeutralWhite
                        )

                        Spacer(Modifier.height(24.dp))

                        LoanProgressBar(
                            percentage = loan.paidPercentage,
                            paidAmount = loan.cuotasPagadas,
                            totalDebt = loan.cuotaTotal,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Spacer(Modifier.height(24.dp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ── PAYMENT CARD ───────────────────────────────────────────
                Card(
                    elevation = CardDefaults.cardElevation(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp),
                    colors = CardDefaults.cardColors(NeutralWhite),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Pago ${loan.paymentType}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeutralBlack
                            )

                            PaymentStatusBadge(hasOverdueInstallments = loan.cuotasRetrasadas > 0)
                        }

                        capturaStatus?.let { captura ->
                            if (captura.totalCapturesCount > 0) {
                                Spacer(modifier = Modifier.height(12.dp))
                                CapturaInfoRow(captura)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    "Cuotas retrasadas",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeutralBlack
                                )
                                Text(
                                    "Cuota actual",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeutralBlack
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Total",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeutralBlack
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "S/ ${formatAmount(loan.montoCuotasRetrasadas)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeutralBlack
                                )
                                Text(
                                    "S/ ${formatAmount(loan.montoCuotaPendiente)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeutralBlack
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "S/ ${formatAmount(loan.totalPendienteCobrar)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralBlack
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onOpenUpload() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Brand400)
                        ) {
                            Text(
                                text = "Pagar",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── BOTTOM ACTION BUTTONS ──────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NeutralWhite)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    if (!loan.isFullyPaid) {
                        Card(
                            onClick = { showPaymentSheet = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = "Cuenta Autorizada",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Brand400
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Card(
                        onClick = { showSupportSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = "Atención al cliente",
                                style = MaterialTheme.typography.labelLarge,
                                color = Brand400
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // ── INSTALLMENT TABLE ──────────────────────────────────────
                val pendingInstallments = loan.installments.filter {
                    it.status == InstallmentStatus.PENDING || it.status == InstallmentStatus.OVERDUE
                }

                if (pendingInstallments.isNotEmpty()) {
                    Text(
                        text = "Cuotas por Pagar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Brand900,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    InstallmentTable(
                        installments = loan.installments,
                        currency = loan.currency,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(96.dp))
            }
        }

        // ── BLOCKING OVERLAY ──────────────────────────────────────────────
        // Rendered ABOVE PullToRefreshBox. Visible only while isRefreshing = true.
        // Intercepts ALL touch events so nothing below is interactive.
        if (isRefreshing) {
            BlockingLoadingOverlay(message = "Actualizando...")
        }
    }

    // ── BOTTOM SHEETS ────────────────────────────────────────────────────
    // Guard with !isRefreshing so they can't be triggered while loading
    if (showPaymentSheet && !isRefreshing) {
        PaymentBottomSheet(
            accounts = loan.paymentAccounts,
            platformActions = platformActions,
            onDismiss = { showPaymentSheet = false }
        )
    }

    if (showSupportSheet && !isRefreshing) {
        SupportBottomSheet(
            contacts = loan.contacts,
            platformActions = platformActions,
            onDismiss = { showSupportSheet = false }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BlockingLoadingOverlay
//
// Sits on top of all content via a Box layer.
// The key trick is .pointerInput(Unit) { awaitPointerEventScope { ... } }
// which consumes every PointerEvent so nothing underneath receives touches.
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun BlockingLoadingOverlay(
    message: String = "Actualizando..."
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            // Semi-transparent scrim — darkens the content below
            .background(Color.Black.copy(alpha = 0.40f))
            // ← CRITICAL: consume ALL touch/pointer events
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent() // absorbs every event; nothing passes through
                    }
                }
            },
        // Center the card on screen (change to Alignment.TopCenter to pin at top)
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = NeutralWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 36.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CircularProgressIndicator(
                    color = Brand400,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralBlack
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PaymentStatusBadge
//
// Shows the payment status with color-coded badge:
// - OVERDUE (red): ErrorDark background with lighter red text
// - ON TIME (green): SuccessDark background with lighter green text
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PaymentStatusBadge(hasOverdueInstallments: Boolean) {
    val (backgroundColor, textColor, statusText) = if (hasOverdueInstallments) {
        Triple(ErrorLight, ErrorDark, "Retrasado")
    } else {
        Triple(SuccessLight, SuccessDark, "Al día")
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CapturaInfoRow
//
// Shown inside the payment card when the vehicle has any capture history.
// Displays how many times it has been captured and, if it is currently in
// captura, a red flag badge.
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CapturaInfoRow(captura: CapturaStatus) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (captura.isInCaptura) ErrorLight else NeutralGray100)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Historial de capturas: ${captura.totalCapturesCount}",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = if (captura.isInCaptura) ErrorDark else NeutralBlack
        )

        if (captura.isInCaptura) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(ErrorDark)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "En captura",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = NeutralWhite
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CapturaAlertFullScreen
//
// Full-screen alert shown when the vehicle is currently in captura. Blocks
// the loan content until the user acknowledges it via "Continuar".
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CapturaAlertFullScreen(
    captura: CapturaStatus,
    onContinue: () -> Unit
) {
    val current = captura.currentCapture

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeutralWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(ErrorLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "!",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = ErrorDark
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Vehículo en captura",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ErrorDark,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tu vehículo con placa ${captura.plate} se encuentra actualmente capturado.",
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralBlack,
                textAlign = TextAlign.Center
            )

            if (current != null) {
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = WarningLight),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        CapturaDetailLine(label = "Tipo", value = current.captureTypeLabel)
                        CapturaDetailLine(label = "Estado", value = current.stateLabel)
                        CapturaDetailLine(label = "Fecha", value = current.capturedAt)
                        if (current.intervencionMonto > 0) {
                            CapturaDetailLine(
                                label = "Monto de intervención",
                                value = "S/ ${formatAmount(current.intervencionMonto)}"
                            )
                        }

                        if (current.reasons.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Motivos",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = WarningDark
                            )
                            current.reasons.forEach { reason ->
                                Text(
                                    text = "• $reason",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeutralBlack,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Brand400)
            ) {
                Text(
                    text = "Continuar",
                    modifier = Modifier.padding(vertical = 8.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CapturaDetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = NeutralGray600
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = NeutralBlack
        )
    }
    Spacer(modifier = Modifier.height(4.dp))
}

// ─────────────────────────────────────────────────────────────────────────────
// BalanceCard — unchanged helper
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun BalanceCard(icon: DrawableResource, title: String, amount: String) {
    Row {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(PurpleDark.copy(0.4f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Light,
                color = NeutralWhite.copy(alpha = 0.65f)
            )
            Text(
                text = amount,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = NeutralWhite
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Preview
// ─────────────────────────────────────────────────────────────────────────────

@Preview
@Composable
private fun PreviewLoanContent() {
    LoanContent(
        loan = Loan(
            id = "L001",
            referenceNo = "CC00001",
            state = "en_curso",
            customer = Customer("C1", "Juan Pérez", "999", "Av 1", "PE", MaritalStatus.SINGLE),
            totalDebt = 15000.0,
            paidAmount = 6000.0,
            pendingAmount = 9000.0,
            paidPercentage = 40.0,
            currency = "PEN",
            plate = "ABC-123",
            paymentType = "mensual",
            cuotaTotal = 12,
            cuotasPagadas = 4,
            cuotasRetrasadas = 1,
            montoCuotasRetrasadas = 1000.0,
            montoCuotaPendiente = 1000.0,
            totalPendienteCobrar = 11000.0,
            installments = listOf(
                Installment(
                    1, "Cuota 1", "2025-01-15", 1000.0,
                    InstallmentStatus.PAID, "2025-01-14", 0.0,
                    LateFeeStatus.NONE, totalConMora = 1000.0
                ),
                Installment(
                    2, "Cuota 2", "2025-02-15", 1000.0,
                    InstallmentStatus.OVERDUE, null, 50.0,
                    LateFeeStatus.PENDING, totalConMora = 1000.0
                ),
                Installment(
                    3, "Cuota 3", "2025-03-15", 1000.0,
                    InstallmentStatus.PENDING, null, 0.0,
                    LateFeeStatus.NONE, totalConMora = 1000.0
                )
            ),
            paymentAccounts = emptyList(),
            contacts = emptyList(),
            unreadCount = 4
        ),
        platformActions = object : PlatformActions {
            override fun copyToClipboard(text: String, label: String) {}
            override fun openDialer(phone: String) {}
            override fun openWhatsApp(phone: String, message: String?, onNotInstalled: () -> Unit) {}
            override fun pickImage(onResult: (String?) -> Unit) {}
            override fun takePhoto(onResult: (String?) -> Unit) {}
            override fun pickVideo(onResult: (String?) -> Unit) {}
            override fun takeVideo(onResult: (String?) -> Unit) {}
            override fun recordAudio(onResult: (String?) -> Unit) {}
            override fun pickAudio(onResult: (String?) -> Unit) {}
            override fun getMediaDurationSeconds(pathOrUri: String, onResult: (Int?) -> Unit) { onResult(null) }
            override fun generateVideoThumbnail(pathOrUri: String, onResult: (String?) -> Unit) { onResult(null) }
            override fun downloadFile(url: String, fileName: String?) {}
            override fun showToast(message: String) {}
            override fun readFileAsBase64(pathOrUri: String, onResult: (String?) -> Unit) {
                onResult("/9j/4AAQSkZJRgABAQAAAQABAAD/")
            }
            override fun getFcmToken(onResult: (String?) -> Unit) { onResult(null) }
            override fun openUrl(url: String) {
                TODO("Not yet implemented")
            }
        },
        customerName = "Juan Pérez",
        onNavigateToNotifications = {},
        onNavigateToProfile = {},
        onRetry = {},
        isRefreshing = false,
        onOpenUpload = {}
    )
}

@Preview
@Composable
private fun PreviewBlockingOverlay() {
    Box(modifier = Modifier.fillMaxSize().background(NeutralWhite)) {
        BlockingLoadingOverlay(message = "Actualizando...")
    }
}