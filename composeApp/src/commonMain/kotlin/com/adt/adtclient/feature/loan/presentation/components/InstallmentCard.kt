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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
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
import com.adt.adtclient.domain.model.LateFeeStatus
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
    modifier: Modifier = Modifier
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

    // Calcular total con mora
    val totalConMora = installment.amount + installment.lateFee
    val hasLateFee = installment.lateFee > 0

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(250)) + slideInVertically(tween(300)) { it / 3 }
    ) {
        Column {
            Row(
                modifier = modifier
                    .fillMaxWidth()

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

                // Name + date + inline summary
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

                    // ★ Inline Summary Row — solo visible si hay mora
                    if (hasLateFee) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = ErrorDark)) {
                                    append("Cuota $currency ${formatAmount(installment.amount)}")
                                }
                                withStyle(SpanStyle(color = ErrorDark)) {
                                    append("  +  ")
                                }
                                withStyle(SpanStyle(color = ErrorDark)) {
                                    append("Mora $currency ${formatAmount(installment.lateFee)}")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Amount + mora label (columna derecha)
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$amountPrefix$currency ${formatAmount(installment.totalConMora)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )

                }
            }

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

@Preview
@Composable
private fun InstallmentCardPreview() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        InstallmentCard(
            installment = Installment(
                number = 1,
                name = "Cuota 1",
                dueDate = "2025-01-15",
                amount = 1500.0,
                paidAt = "2025-01-10T14:30:00Z",
                lateFee = 0.0,
                lateFeeStatus = LateFeeStatus.PAID,
                status = InstallmentStatus.PAID,
                voucherUrl = "https://example.com/voucher/1",
                voucherUrlExpiresAt = "2025-01-20T12:00:00Z",
                totalConMora = 1500.0
            ),
            index = 0,
            currency = "$"
        )
        InstallmentCard(
            installment = Installment(
                number = 2,
                name = "Cuota 2",
                dueDate = "2025-02-15",
                amount = 1500.0,
                paidAt = null,
                lateFee = 50.0,
                lateFeeStatus = LateFeeStatus.PENDING,
                status = InstallmentStatus.OVERDUE,
                voucherUrl = null,
                voucherUrlExpiresAt = null
            ),
            index = 1,
            currency = "$",
            isLast = true
        )
    }
}