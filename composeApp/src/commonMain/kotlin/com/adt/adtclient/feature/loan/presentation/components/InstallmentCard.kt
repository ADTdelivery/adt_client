package com.adt.adtclient.feature.loan.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.WarningDark
import com.adt.adtclient.domain.model.Installment
import kotlinx.coroutines.delay
import com.adt.adtclient.domain.model.InstallmentStatus
import kotlin.time.Instant
import kotlin.time.Clock
import androidx.compose.material3.Text as M3Text

/**
 * Card-style installment item inspired by modern transaction lists.
 * Shows: status icon | name + date | amount + status label
 */
@Composable
fun InstallmentCard(
    installment: Installment,
    index: Int,
    currency: String,
    isLast: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 60L)
        visible = true
    }

    val statusColor = when (installment.status) {
        InstallmentStatus.PAID -> SuccessDark
        InstallmentStatus.OVERDUE -> ErrorDark
        InstallmentStatus.PENDING -> NeutralGray500
        InstallmentStatus.DEFERRED -> WarningDark
    }

    val statusLabel = when (installment.status) {
        InstallmentStatus.PAID -> "Pagado"
        InstallmentStatus.OVERDUE -> "En mora"
        InstallmentStatus.PENDING -> "Pendiente"
        InstallmentStatus.DEFERRED -> "Diferido"
    }

    val statusIcon = when (installment.status) {
        InstallmentStatus.PAID -> "✓"
        InstallmentStatus.OVERDUE -> "!"
        InstallmentStatus.PENDING -> "•"
        InstallmentStatus.DEFERRED -> "↻"
    }

    val amountPrefix = when (installment.status) {
        InstallmentStatus.PAID -> "+"
        InstallmentStatus.OVERDUE -> "-"
        else -> ""
    }

    // Precompute voucher validity so we can guard the click action
    val hasVoucher = !installment.voucherUrl.isNullOrBlank()
    val voucherValid = if (!hasVoucher) false else {
        installment.voucherUrlExpiresAt?.let { expires ->
            try {
                val exp = Instant.parse(expires)
                val now = Clock.System.now()
                val marginMs = 5 * 60 * 1000L
                now.toEpochMilliseconds() < (exp.toEpochMilliseconds() - marginMs)
            } catch (_: Exception) {
                true
            }
        } ?: true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(250)) + slideInVertically(tween(300)) { it / 3 }
    ) {
        Column {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .clickable {
                        // Only allow opening upload screen when there is no valid voucher
                        if (!voucherValid) {
                            onClick()
                        }
                    }
                    .padding(horizontal = 4.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status circle icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = statusIcon,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Name + date
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${installment.name} | $statusLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatDate(installment.dueDate),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralGray500
                    )
                }

                // Amount + label
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$amountPrefix$currency ${formatAmount(installment.amount)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                    if (installment.lateFee > 0) {
                        Text(
                            text = "Mora: $currency ${formatAmount(installment.lateFee)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ErrorDark
                        )
                    }
                    // Voucher indicator (precomputed above)
                    Spacer(modifier = Modifier.height(6.dp))
                    if (voucherValid) {
                        M3Text(text = "📎", fontSize = 16.sp, color = SuccessDark)
                    } else {
                        M3Text(text = "⤴️", fontSize = 16.sp, color = NeutralGray500)
                    }
                }
            }

            // Divider between items (except last)
            if (!isLast) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 52.dp),
                    color = NeutralGray300.copy(alpha = 0.5f),
                    thickness = 0.5.dp
                )
            }
        }
    }
}

/**
 * Formats "2025-01-15" → "15 Feb, 2025"
 */
private fun formatDate(iso: String): String {
    if (iso.length < 10) return iso
    val months = listOf(
        "Ene", "Feb", "Mar", "Abr", "May", "Jun",
        "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
    )
    return try {
        val day = iso.substring(8, 10).trimStart('0')
        val monthIdx = iso.substring(5, 7).toInt() - 1
        val year = iso.substring(0, 4)
        "$day ${months.getOrElse(monthIdx) { "???" }}, $year"
    } catch (_: Exception) {
        iso
    }
}
