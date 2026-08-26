package com.adt.adtclient.feature.loan.presentation.payment

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.secure
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.PurpleLight
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.domain.model.PaymentAccount
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

/**
 * Rediseñado (2026-08-25) para que "Cuenta autorizada" se vea consistente
 * con el hub actual de "Mi Vehículo" (`VehicleHomeScreen`/`VehicleGrid`):
 * mismos tokens `PurpleAccent`/`PurpleLight` + `NeutralGray*` (antes usaba
 * `Brand*`) y badges cuadrados redondeados en vez de círculos con emoji.
 * Los datos siguen viniendo de `loan.paymentAccounts` (mismo service de
 * siempre) — este sheet ya se reusa tal cual desde `VehicleHomeScreen`
 * (`onCuentaAutorizadaClick`, ver App.kt) además de `LoanScreen`, sin
 * cambios de comportamiento.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentBottomSheet(
    accounts: List<PaymentAccount>,
    platformActions: PlatformActions,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = NeutralWhite,
        scrimColor = Color.Black.copy(alpha = 0.60f),
        dragHandle = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(NeutralGray300)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(PurpleLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.secure),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            colorFilter = ColorFilter.tint(PurpleAccent)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Cuentas autorizadas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeutralGray900
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(NeutralGray200)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "✕", color = NeutralGray600, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = NeutralGray200, thickness = 1.dp)

            // Account items
            accounts.forEachIndexed { index, account ->
                PaymentAccountItem(
                    account = account,
                    platformActions = platformActions
                )
                if (index < accounts.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = NeutralGray200,
                        thickness = 1.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PaymentAccountItem(
    account: PaymentAccount,
    platformActions: PlatformActions
) {
    var copied by remember { mutableStateOf(false) }

    // Reset copy icon after exactly 1000ms
    LaunchedEffect(copied) {
        if (copied) {
            delay(1000L)
            copied = false
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Badge cuadrado redondeado con la inicial del banco — mismo
        // lenguaje visual que los íconos de VehicleGrid.
        Box(
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(PurpleLight),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = account.name.take(1).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PurpleAccent
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = NeutralGray900
            )
            Text(
                text = account.accountNumber,
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralGray600
            )
        }

        // Copy button — mismo badge cuadrado redondeado que el resto del sheet.
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PurpleLight)
                .clickable {
                    if (!copied) {
                        platformActions.copyToClipboard(
                            text = account.accountNumber, // FULL unmasked number
                            label = "account_number"
                        )
                        copied = true
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (copied) "✓" else "❐",
                color = if (copied) SuccessDark else PurpleAccent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
