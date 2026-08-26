package com.adt.adtclient.feature.preventivemaintenance.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.platform.MaintLog
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.toUiState
import com.adt.adtclient.domain.model.MaintenanceOrigin
import com.adt.adtclient.domain.model.PendingMaintenanceItem
import com.adt.adtclient.domain.repository.PreventiveMaintenanceRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AttentionUiEvent {
    data class Success(val reglaId: Int) : AttentionUiEvent()
    data class Error(val message: String) : AttentionUiEvent()
}

class PreventiveMaintenanceViewModel(
    private val repository: PreventiveMaintenanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<PendingMaintenanceItem>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<PendingMaintenanceItem>>> = _uiState.asStateFlow()

    private val _origenes = MutableStateFlow<List<MaintenanceOrigin>>(emptyList())
    val origenes: StateFlow<List<MaintenanceOrigin>> = _origenes.asStateFlow()

    private val _isSubmittingAtencion = MutableStateFlow(false)
    val isSubmittingAtencion: StateFlow<Boolean> = _isSubmittingAtencion.asStateFlow()

    private val _navigateToLogin = MutableSharedFlow<Unit>()
    val navigateToLogin = _navigateToLogin.asSharedFlow()

    private val _attentionEvents = MutableSharedFlow<AttentionUiEvent>()
    val attentionEvents = _attentionEvents.asSharedFlow()

    private var origenesLoaded = false

    init {
        loadPendientes()
    }

    fun loadPendientes() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val plate = sessionManager.getPlate().orEmpty()
            MaintLog.d("ViewModel", "loadPendientes: GET /pendientes plate=$plate")
            val result = repository.getPendientes(plate)
            result
                .onSuccess { items ->
                    MaintLog.d("ViewModel", "loadPendientes: success, ${items.size} item(s)")
                }
                .onFailure { error ->
                    val code = (error as? ApiException)?.code
                    MaintLog.e("ViewModel", "loadPendientes: failed code=$code", error)
                    if (code == ApiErrorCodes.TOKEN_EXPIRED || code == ApiErrorCodes.TOKEN_INVALID) {
                        MaintLog.d("ViewModel", "loadPendientes: token invalid/expired, navigating to login")
                        sessionManager.clearSession()
                        _navigateToLogin.emit(Unit)
                    }
                }
            _uiState.value = result.toUiState()
        }
    }

    fun loadOrigenes() {
        if (origenesLoaded) {
            MaintLog.d("ViewModel", "loadOrigenes: already cached, skipping (${origenes.value.size} item(s))")
            return
        }
        viewModelScope.launch {
            MaintLog.d("ViewModel", "loadOrigenes: GET /origenes")
            repository.getOrigenes()
                .onSuccess {
                    MaintLog.d("ViewModel", "loadOrigenes: success, ${it.size} origen(es)")
                    origenesLoaded = true
                    _origenes.value = it
                }
                .onFailure { error ->
                    MaintLog.e("ViewModel", "loadOrigenes: failed", error)
                }
        }
    }

    fun registerAtencion(
        reglaId: Int,
        origenId: Int,
        observaciones: String?,
        kmAtencion: Double?
    ) {
        viewModelScope.launch {
            _isSubmittingAtencion.value = true
            val plate = sessionManager.getPlate().orEmpty()
            MaintLog.d(
                "ViewModel",
                "registerAtencion: POST /atencion plate=$plate reglaId=$reglaId origenId=$origenId " +
                    "observaciones=$observaciones kmAtencion=$kmAtencion"
            )
            repository.registerAtencion(plate, reglaId, origenId, observaciones, kmAtencion)
                .onSuccess { result ->
                    MaintLog.d("ViewModel", "registerAtencion: success ordenAtencionId=${result.ordenAtencionId}")
                    _isSubmittingAtencion.value = false
                    _attentionEvents.emit(AttentionUiEvent.Success(reglaId))
                    loadPendientes()
                }
                .onFailure { error ->
                    val code = (error as? ApiException)?.code
                    MaintLog.e("ViewModel", "registerAtencion: failed code=$code", error)
                    _isSubmittingAtencion.value = false
                    _attentionEvents.emit(
                        AttentionUiEvent.Error(error.message ?: "No se pudo registrar el mantenimiento")
                    )
                }
        }
    }
}
