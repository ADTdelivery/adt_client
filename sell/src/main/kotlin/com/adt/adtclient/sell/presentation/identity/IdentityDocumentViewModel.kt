package com.adt.adtclient.sell.presentation.identity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.data.remote.dto.DocumentStatusDto
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryDataDto
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryRawUseCase
import com.adt.adtclient.sell.domain.usecase.UpdateExpedienteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class IdentityDocumentUiState(
    val isLoading: Boolean = false,
    val expedienteId: Int = 0,
    val isPeruvian: Boolean = true,
    val dniFrente: DocumentStatus = DocumentStatus(),
    val dniReverso: DocumentStatus = DocumentStatus(),
    val ceFrente: DocumentStatus = DocumentStatus(),
    val ceReverso: DocumentStatus = DocumentStatus(),
    val pasaporteFrente: DocumentStatus = DocumentStatus(),
    val pasaporteReverso: DocumentStatus = DocumentStatus(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class DocumentStatus(
    val present: Boolean = false,
    val state: String = "pending",
    val obs: String? = null
)

class IdentityDocumentViewModel(
    private val expedienteId: Int,
    private val asesoraId: Int,
    private val getSummaryRawUseCase: GetExpedienteSummaryRawUseCase,
    private val updateExpedienteUseCase: UpdateExpedienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(IdentityDocumentUiState(expedienteId = expedienteId))
    val uiState: StateFlow<IdentityDocumentUiState> = _uiState.asStateFlow()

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
        val identity = dto.identity ?: emptyMap()
        
        fun parseDoc(key: String): DocumentStatus {
            val doc = identity[key] as? Map<*, *> ?: return DocumentStatus()
            return DocumentStatus(
                present = doc["present"] as? Boolean ?: false,
                state = doc["state"] as? String ?: "pending",
                obs = doc["obs"] as? String
            )
        }

        val isPeruvian = dto.meta.cliente.nacionalidad?.lowercase()?.contains("peru") == true

        _uiState.value = _uiState.value.copy(
            isLoading = false,
            isPeruvian = isPeruvian,
            dniFrente = parseDoc("dni_frente"),
            dniReverso = parseDoc("dni_reverso"),
            ceFrente = parseDoc("ce_frente"),
            ceReverso = parseDoc("ce_reverso"),
            pasaporteFrente = parseDoc("pasaporte_frente"),
            pasaporteReverso = parseDoc("pasaporte_reverso")
        )
    }

    fun onUploadImage(field: String, base64: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, successMessage = null)
            val result = updateExpedienteUseCase(expedienteId, mapOf(field to base64))
            
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(successMessage = "Imagen subida con éxito")
                    loadData()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = error.message)
                }
            )
        }
    }
}
