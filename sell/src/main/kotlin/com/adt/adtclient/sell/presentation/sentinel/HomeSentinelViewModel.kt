package com.adt.adtclient.sell.presentation.sentinel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.data.model.SentinelReportData
import com.adt.adtclient.sell.domain.usecase.GetSentinelReportUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SentinelUiState {
    object Idle : SentinelUiState()
    object Loading : SentinelUiState()
    data class Success(val report: SentinelReportData) : SentinelUiState()
    object NoReportFound : SentinelUiState()
    data class Error(val message: String) : SentinelUiState()
}

class HomeSentinelViewModel(
    private val getSentinelReportUseCase: GetSentinelReportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SentinelUiState>(SentinelUiState.Idle)
    val uiState: StateFlow<SentinelUiState> = _uiState.asStateFlow()

    fun searchReport(documentNumber: String) {
        if (documentNumber.length < 8) {
            _uiState.value = SentinelUiState.Error("El documento debe tener 8 dígitos como mínimo")
            return
        }

        viewModelScope.launch {
            _uiState.value = SentinelUiState.Loading

            getSentinelReportUseCase(documentNumber)
                .onSuccess { report ->
                    if (report != null) {
                        _uiState.value = SentinelUiState.Success(report)
                    } else {
                        _uiState.value = SentinelUiState.NoReportFound
                    }
                }
                .onFailure { error ->
                    _uiState.value = SentinelUiState.Error(
                        error.message ?: "Error al buscar el reporte"
                    )
                }
        }
    }

    fun resetState() {
        _uiState.value = SentinelUiState.Idle
    }
}
