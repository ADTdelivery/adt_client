package com.adt.adtclient.sell.presentation.vehicle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.domain.model.Vehicle
import com.adt.adtclient.sell.domain.model.VehicleInventory
import com.adt.adtclient.sell.domain.usecase.CreateExpedienteUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SelectVehicleUiState(
    val partnerId: Int = 0,
    val partnerName: String = "",
    val clientId: String = "",
    val searchQuery: String = "",
    val selectedFilter: VehicleFilter = VehicleFilter.ALL,
    val vehicles: List<Vehicle> = VehicleInventory.vehicles,
    val selectedVehicleId: Int? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class SelectVehicleEvent {
    data class ExpedienteCreated(val expedienteId: Int) : SelectVehicleEvent()
    data class Error(val message: String) : SelectVehicleEvent()
}

enum class VehicleFilter {
    ALL,
    SUV,
    ELECTRIC,
    HYBRID
}

class SelectVehicleViewModel(
    private val partnerId: Int,
    private val partnerName: String,
    private val asesoraId: Int,
    private val createExpedienteUseCase: CreateExpedienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SelectVehicleUiState(
            partnerId = partnerId,
            partnerName = partnerName,
            clientId = "#${partnerId}"
        )
    )
    val uiState: StateFlow<SelectVehicleUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SelectVehicleEvent>()
    val events: SharedFlow<SelectVehicleEvent> = _events.asSharedFlow()

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun onFilterChanged(filter: VehicleFilter) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
    }

    fun onVehicleSelected(vehicleId: Int) {
        _uiState.value = _uiState.value.copy(selectedVehicleId = vehicleId)
    }

    fun createExpediente() {
        val selectedVehicleId = _uiState.value.selectedVehicleId ?: return
        val vehicle = _uiState.value.vehicles.find { it.id == selectedVehicleId } ?: return

        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                val result = createExpedienteUseCase(
                    clienteId = partnerId,
                    vehiculo = vehicle.code,
                    asesoraId = asesoraId,
                    documents = emptyMap(),
                    additionalData = emptyMap()
                )

                result.fold(
                    onSuccess = { expedienteId ->
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        _events.emit(SelectVehicleEvent.ExpedienteCreated(expedienteId))
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(isLoading = false, error = error.message)
                        _events.emit(SelectVehicleEvent.Error(error.message ?: "Error desconocido"))
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                _events.emit(SelectVehicleEvent.Error(e.message ?: "Error inesperado"))
            }
        }
    }
}
