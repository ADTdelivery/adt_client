package com.adt.adtclient.feature.loan.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.adt.adtclient.domain.model.Installment

/**
 * Installment list with card-style items.
 * Shows all installments in original order.
 */
@Composable
fun InstallmentTable(
    installments: List<Installment>,
    currency: String,
    modifier: Modifier = Modifier,
    onInstallmentClick: (Installment) -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        installments.forEachIndexed { index, installment ->
            InstallmentCard(
                installment,
                index,
                currency,
                index == installments.lastIndex,
                Modifier
            ) {
                onInstallmentClick(installment)
            }
        }
    }
}
