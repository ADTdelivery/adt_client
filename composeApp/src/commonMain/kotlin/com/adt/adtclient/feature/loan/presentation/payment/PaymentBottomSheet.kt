package com.adt.adtclient.feature.loan.presentation.payment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.Brand400
import com.adt.adtclient.core.ui.theme.Brand800
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.domain.model.PaymentAccount
import kotlinx.coroutines.delay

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
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cuentas autorizadas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Brand800
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "✕", color = NeutralGray500, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = NeutralGray300, thickness = 1.dp)

            // Account items
            accounts.forEachIndexed { index, account ->
                PaymentAccountItem(
                    account = account,
                    platformActions = platformActions
                )
                if (index < accounts.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Brand400.copy(alpha = 0.2f),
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
        // Bank logo placeholder
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Brand400.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = account.name.take(1).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Brand400
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Brand800
            )
            Text(
                text = account.accountNumber,
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralGray500
            )
        }

        // Copy button
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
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
                text = if (copied) "✓" else "📋",
                color = if (copied) SuccessDark else Brand400,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
