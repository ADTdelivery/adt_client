package com.adt.adtclient.feature.papeletas.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.data.dto.RegisterPapeletaRequest
import com.adt.adtclient.domain.model.Papeleta
import com.adt.adtclient.domain.repository.PapeletasRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PapeletasViewModel(
    private val papeletasRepository: PapeletasRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Papeleta>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Papeleta>>> = _uiState.asStateFlow()

    private val _navigateToLogin = MutableSharedFlow<Unit>()
    val navigateToLogin = _navigateToLogin.asSharedFlow()

    fun loadPapeletas() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val vehicleId = sessionManager.getVehicleId() ?: 0L
            papeletasRepository.getPapeletas(vehicleId)
                .onSuccess { list -> _uiState.value = UiState.Success(list) }
                .onFailure { error ->
                    val code = (error as? ApiException)?.code
                    when (code) {
                        ApiErrorCodes.TOKEN_EXPIRED,
                        ApiErrorCodes.TOKEN_INVALID,
                        ApiErrorCodes.TOKEN_MISSING -> {
                            sessionManager.clearSession()
                            _navigateToLogin.emit(Unit)
                        }
                        else -> _uiState.value = UiState.Error(code = code ?: "UNKNOWN", message = error.message ?: "Error inesperado")
                    }
                }
        }
    }

    fun registerPapeleta(request: RegisterPapeletaRequest, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            papeletasRepository.registerPapeleta(request).fold(onSuccess = {
                onSuccess()
                loadPapeletas()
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

