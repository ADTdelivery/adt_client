package com.adt.adtclient.sell.presentation.loansummary

import androidx.lifecycle.ViewModel
import com.adt.adtclient.sell.domain.model.Vehicle
import com.adt.adtclient.sell.domain.model.VehicleInventory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LoanSummaryViewModel(
    partnerId: Int,
    partnerName: String,
    vehicleId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LoanSummaryUiState(
            partnerId = partnerId,
            partnerName = partnerName,
            odooId = "OD-${partnerId}",
            vehicle = VehicleInventory.vehicles.find { it.id == vehicleId }
        )
    )
    val uiState: StateFlow<LoanSummaryUiState> = _uiState.asStateFlow()
}
