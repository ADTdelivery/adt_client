package com.adt.adtclient.sell.presentation.recibo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryDataDto
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryRawUseCase
import com.adt.adtclient.sell.domain.usecase.UpdateExpedienteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReciboUiState(
    val isLoading: Boolean = false,
    val expedienteId: Int = 0,
    val recibo: DocumentStatus = DocumentStatus(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class DocumentStatus(
    val present: Boolean = false,
    val state: String = "pending",
    val obs: String? = null
)

class ReciboViewModel(
    private val expedienteId: Int,
    private val asesoraId: Int,
    private val getSummaryRawUseCase: GetExpedienteSummaryRawUseCase,
    private val updateExpedienteUseCase: UpdateExpedienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReciboUiState(expedienteId = expedienteId))
    val uiState: StateFlow<ReciboUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = getSummaryRawUseCase(asesoraId)

            result.fold(
                onSuccess = { summaryList ->
                    val expedienteData = summaryList.find { it.meta.expedienteId == expedienteId }
                    if (expedienteData != null) {
                        mapDtoToState(expedienteData)
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Expediente no encontrado")
                    }
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = error.message)
                }
            )
        }
    }

    private fun mapDtoToState(dto: ExpedienteSummaryDataDto) {
        val recibo = dto.recibo
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            recibo = DocumentStatus(
                present = recibo?.present ?: false,
                state = recibo?.state ?: "pending",
                obs = recibo?.obs
            )
        )
    }

    fun onUploadImage(base64: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, successMessage = null)
            val result = updateExpedienteUseCase(expedienteId, mapOf("foto_recibo" to base64))

            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(successMessage = "Recibo subido con éxito")
                    loadData()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = error.message)
                }
            )
        }
    }
}

