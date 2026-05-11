package com.adt.adtclient.feature.loan.presentation.home

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.deluxe
import adtclient.composeapp.generated.resources.down_arrow
import adtclient.composeapp.generated.resources.up_arrow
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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.Brand400
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.NeutralBlack
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleDark
import com.adt.adtclient.core.ui.theme.PurpleDark900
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

    // Token expired → navigate to login
    LaunchedEffect(Unit) {
        viewModel.navigateToLogin.collectLatest {
            onNavigateToLogin()
        }
    }

    // show refreshing while viewModel is loading
    val isRefreshing = uiState is UiState.Loading

    when (val state = uiState) {
        is UiState.Loading -> {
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
            // success: data will be rendered below; isRefreshing is derived from uiState
            LoanContent(
                loan = state.data,
                platformActions = platformActions,
                customerName = customerName,
                onNavigateToNotifications = onNavigateToNotifications,
                onNavigateToProfile = onNavigateToProfile,
                onRetry = { viewModel.loadLoan() },
                isRefreshing = isRefreshing,
                onOpenUpload = onOpenUpload
            )
        }

        is UiState.Idle -> { /* Should not happen */
        }
    }
}

@Composable
private fun LoanContent(
    loan: Loan,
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeutralWhite)
    ) {
        // Scrollable content
        // Swipe-to-refresh state (nested scroll based)
        var pull by remember { mutableStateOf(0f) }
        val threshold = 120f
        // use lifted isRefreshing via parameter
        val density = LocalDensity.current

        val nestedConnection = remember {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    // only react to user drag and when at top of content
                    if (source == NestedScrollSource.UserInput && scrollState.value == 0 && available.y > 0f) {
                        val dy = available.y
                        pull += dy
                        if (pull >= threshold && !isRefreshing) {
                            // trigger refresh (UI will show loading because isRefreshing is derived from uiState)
                            pull = 0f
                            platformActions.showToast("Refrescando datos...")
                            onRetry()
                        }
                        // consume the vertical portion we used
                        return Offset(0f, dy)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    // reset pull on fling end
                    pull = 0f
                    return Velocity.Zero
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .nestedScroll(nestedConnection)
                .verticalScroll(scrollState)
        ) {
            // Pull indicator area
            val indicatorHeight: Dp =
                with(density) { (((pull.coerceAtMost(threshold) / threshold) * 56f)).toDp() }
            AnimatedVisibility(visible = pull > 0f || isRefreshing) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isRefreshing) 56.dp else indicatorHeight),
                    contentAlignment = Alignment.Center
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator()
                    } else {
                        // show a small progress proportional
                        CircularProgressIndicator(progress = (pull.coerceAtMost(threshold) / threshold))
                    }
                }
            }

            // ── MOTO CARD ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                PurpleDark,
                                PurpleDark900
                            )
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

//                    Text(
//                        text = "Pago: ${loan.paymentType.replaceFirstChar { c -> c.uppercase() }}",
//                        style = MaterialTheme.typography.bodySmall,
//                        color = NeutralWhite.copy(alpha = 0.85f)
//                    )

                    Spacer(Modifier.height(24.dp))
                    // ── PROGRESS BAR ──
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
                    Text(
                        "Pago ${loan.paymentType}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeutralBlack
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Cuotas retrasadas", style = MaterialTheme.typography.bodyMedium, color = NeutralBlack)
                            Text("Cuota actual", style = MaterialTheme.typography.bodyMedium, color = NeutralBlack)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Total", style = MaterialTheme.typography.bodyMedium, color = NeutralBlack)
                        }
                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            Text("S/ ${formatAmount(loan.montoCuotasRetrasadas)}", style = MaterialTheme.typography.bodyMedium, color = NeutralBlack)
                            Text("S/ ${formatAmount(loan.montoCuotaPendiente)}", style = MaterialTheme.typography.bodyMedium, color = NeutralBlack)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("S/ ${formatAmount(loan.totalPendienteCobrar)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = NeutralBlack)
                        }
                    }
                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )
                    Button(
                        onClick = { onOpenUpload() },
                        modifier = Modifier
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Brand400
                        )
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

            // ── STICKY BOTTOM BUTTONS ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NeutralWhite)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Hide "Pagar Cuota" if fully paid
                if (!loan.isFullyPaid) {
                    Card(
                        onClick = { showPaymentSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
//                        border = BorderStroke(1.dp, Brand400),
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
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    //border = BorderStroke(1.dp, PurpleDark),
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

            // ── INSTALLMENT TABLE ──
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

            Spacer(modifier = Modifier.height(16.dp))
        }


    }

    // Payment Bottom Sheet
    if (showPaymentSheet) {
        PaymentBottomSheet(
            accounts = loan.paymentAccounts,
            platformActions = platformActions,
            onDismiss = { showPaymentSheet = false }
        )
    }

    // Support Bottom Sheet
    if (showSupportSheet) {
        SupportBottomSheet(
            contacts = loan.contacts,
            platformActions = platformActions,
            onDismiss = { showSupportSheet = false }
        )
    }
}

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
                contentDescription = "Notifications",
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
                    1,
                    "Cuota 1",
                    "2025-01-15",
                    1000.0,
                    InstallmentStatus.PAID,
                    "2025-01-14",
                    0.0,
                    LateFeeStatus.NONE,
                    totalConMora = 1000.0
                ),
                Installment(
                    2,
                    "Cuota 2",
                    "2025-02-15",
                    1000.0,
                    InstallmentStatus.OVERDUE,
                    null,
                    50.0,
                    LateFeeStatus.PENDING,
                    totalConMora = 1000.0
                ),
                Installment(
                    3,
                    "Cuota 3",
                    "2025-03-15",
                    1000.0,
                    InstallmentStatus.PENDING,
                    null,
                    0.0,
                    LateFeeStatus.NONE,
                    totalConMora = 1000.0
                )
            ),
            paymentAccounts = emptyList(),
            contacts = emptyList(),
            unreadCount = 4
        ),
        platformActions = object : PlatformActions {
            override fun copyToClipboard(text: String, label: String) {
                TODO("Not yet implemented")
            }

            override fun openDialer(phone: String) {
                TODO("Not yet implemented")
            }

            override fun openWhatsApp(phone: String, onNotInstalled: () -> Unit) {
                TODO("Not yet implemented")
            }

            override fun pickImage(onResult: (String?) -> Unit) {
                TODO("Not yet implemented")
            }

            override fun takePhoto(onResult: (String?) -> Unit) {
                TODO("Not yet implemented")
            }

            override fun downloadFile(url: String, fileName: String?) {
                TODO("Not yet implemented")
            }

            override fun showToast(message: String) {
                TODO("Not yet implemented")
            }

            override fun readFileAsBase64(pathOrUri: String, onResult: (String?) -> Unit) {
                onResult("/9j/4AAQSkZJRgABAQAAAQABAAD/")
            }

            override fun getFcmToken(onResult: (String?) -> Unit) {
                onResult(null)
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