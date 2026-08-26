package com.adt.adtclient.feature.maintenance.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.data.dto.CreateMaintenanceRequest
import com.adt.adtclient.domain.model.MaintenanceLine
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MaintenanceViewModel(
    private val maintenanceRepository: com.adt.adtclient.domain.repository.MaintenanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<MaintenanceLine>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<MaintenanceLine>>> = _uiState.asStateFlow()

    private val _navigateToLogin = MutableSharedFlow<Unit>()
    val navigateToLogin = _navigateToLogin.asSharedFlow()

    fun loadMaintenanceLines() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val vehicleId = sessionManager.getVehicleId() ?: 0L
            val result = maintenanceRepository.getMaintenanceLines(vehicleId)
            result.fold(onSuccess = { lines ->
                _uiState.value = UiState.Success(lines)
            }, onFailure = { error ->
                val code = (error as? ApiException)?.code
                when (code) {
                    ApiErrorCodes.TOKEN_EXPIRED,
                    ApiErrorCodes.TOKEN_INVALID,
                    ApiErrorCodes.TOKEN_MISSING -> {
                        sessionManager.clearSession()
                        _navigateToLogin.emit(Unit)
                    }
                    else -> {
                        _uiState.value = UiState.Error(code = code ?: "UNKNOWN", message = error.message ?: "Error inesperado")
                    }
                }
            })
        }
    }

    fun createMaintenance(request: CreateMaintenanceRequest, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val vehicleId = sessionManager.getVehicleId() ?: 0L
            val result = maintenanceRepository.createMaintenance(request)
            result.fold(onSuccess = {
                onSuccess()
                loadMaintenanceLines()
            }, onFailure = { error ->
                val code = (error as? ApiException)?.code
                when (code) {
                    ApiErrorCodes.TOKEN_EXPIRED,
                    ApiErrorCodes.TOKEN_INVALID,
                    ApiErrorCodes.TOKEN_MISSING -> {
                        sessionManager.clearSession()
                        _navigateToLogin.emit(Unit)
                    }
                    else -> onError(error.message ?: "Error inesperado")
                }
                _uiState.value = UiState.Error(code = code ?: "UNKNOWN", message = error.message ?: "Error inesperado")
            })
        }
    }
}
