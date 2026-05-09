package com.adt.adtclient.feature.loan.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.adt.adtclient.domain.model.Installment
import com.adt.adtclient.domain.model.InstallmentStatus

/**
 * Installment list with card-style items.
 * Shows only pending and overdue installments.
 */
@Composable
fun InstallmentTable(
    installments: List<Installment>,
    currency: String,
    modifier: Modifier = Modifier
) {
    val pendingInstallments = installments.filter {
        it.status == InstallmentStatus.PENDING || it.status == InstallmentStatus.OVERDUE
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        pendingInstallments.forEachIndexed { index, installment ->
            InstallmentCard(
                installment,
                index,
                currency,
                index == pendingInstallments.lastIndex,
                Modifier
            )
        }
    }
}
