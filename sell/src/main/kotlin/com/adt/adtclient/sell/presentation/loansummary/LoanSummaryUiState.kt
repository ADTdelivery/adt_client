package com.adt.adtclient.sell.presentation.loansummary

import com.adt.adtclient.sell.domain.model.Vehicle

data class LoanSummaryUiState(
    val partnerId: Int = 0,
    val partnerName: String = "",
    val odooId: String = "",
    val vehicle: Vehicle? = null,
    val isReadyToSync: Boolean = true
)
