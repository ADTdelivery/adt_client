package com.adt.adtclient.feature.loan.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.ui.theme.ErrorBg
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.SuccessLight
import com.adt.adtclient.core.ui.theme.WarningDark
import com.adt.adtclient.core.ui.theme.WarningLight
import com.adt.adtclient.domain.model.Installment
import com.adt.adtclient.domain.model.InstallmentStatus
import kotlinx.coroutines.delay

/**
 * Single installment row with stagger animation and status badge.
 */
@Composable
fun InstallmentRow(
    installment: Installment,
    index: Int,
    currency: String,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 50L) // Stagger: 50ms between each row
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 2 }
    ) {
        val isOverdue = installment.status == InstallmentStatus.OVERDUE
        val rowBg = when {
            isOverdue -> ErrorBg
            index % 2 == 0 -> NeutralWhite
            else -> NeutralGray100
        }

        Row(
            modifier = modifier
                .fillMaxWidth()
                .background(rowBg)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Number
            Text(
                text = installment.number.toString().padStart(2, '0'),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = if (isOverdue) ErrorDark else NeutralGray500,
                modifier = Modifier.weight(0.12f)
            )
            // Due date
            Text(
                text = formatDueDate(installment.dueDate),
                style = MaterialTheme.typography.bodySmall,
                color = if (isOverdue) ErrorDark else NeutralGray500,
                modifier = Modifier.weight(0.3f)
            )
            // Amount
            Text(
                text = "${formatAmount(installment.amount)}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isOverdue) ErrorDark else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(0.3f),
                textAlign = TextAlign.End
            )
            // Status badge
            InstallmentBadge(
                status = installment.status,
                modifier = Modifier.weight(0.28f)
            )
        }
    }
}

@Composable
fun InstallmentBadge(
    status: InstallmentStatus,
    modifier: Modifier = Modifier
) {
    val (text, bgColor, textColor) = when (status) {
        InstallmentStatus.PAID -> Triple("Pagado", SuccessLight, SuccessDark)
        InstallmentStatus.PENDING -> Triple("Pendiente", NeutralGray100, NeutralGray500)
        InstallmentStatus.OVERDUE -> Triple("En mora", ErrorBg, ErrorDark)
        InstallmentStatus.DEFERRED -> Triple("Diferido", WarningLight, WarningDark)
    }

    Box(
        modifier = modifier.padding(start = 8.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(bgColor)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

/**
 * Formats "2025-01-15" → "15-ene"
 */
private fun formatDueDate(iso: String): String {
    if (iso.length < 10) return iso
    val months = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    return try {
        val day = iso.substring(8, 10)
        val monthIdx = iso.substring(5, 7).toInt() - 1
        "$day-${months.getOrElse(monthIdx) { "???" }}"
    } catch (_: Exception) {
        iso
    }
}
