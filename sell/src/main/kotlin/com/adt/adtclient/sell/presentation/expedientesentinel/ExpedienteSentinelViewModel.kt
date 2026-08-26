package com.adt.adtclient.sell.presentation.expedientesentinel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryDataDto
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryRawUseCase
import com.adt.adtclient.sell.domain.usecase.UpdateExpedienteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExpedienteSentinelUiState(
    val isLoading: Boolean = false,
    val expedienteId: Int = 0,
    val sentinel1: DocumentStatus = DocumentStatus(),
    val sentinel2: DocumentStatus = DocumentStatus(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class DocumentStatus(
    val present: Boolean = false,
    val state: String = "pending",
    val obs: String? = null
)

class ExpedienteSentinelViewModel(
    private val expedienteId: Int,
    private val asesoraId: Int,
    private val getSummaryRawUseCase: GetExpedienteSummaryRawUseCase,
    private val updateExpedienteUseCase: UpdateExpedienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpedienteSentinelUiState(expedienteId = expedienteId))
    val uiState: StateFlow<ExpedienteSentinelUiState> = _uiState.asStateFlow()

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
        val sentinel = dto.sentinel ?: emptyMap()

        fun parseSentinel(key: String): DocumentStatus {
            val doc = sentinel[key] as? Map<*, *> ?: return DocumentStatus()
            return DocumentStatus(
                present = doc["present"] as? Boolean ?: false,
                state = doc["state"] as? String ?: "pending",
                obs = doc["obs"] as? String
            )
        }

        _uiState.value = _uiState.value.copy(
            isLoading = false,
            sentinel1 = parseSentinel("sentinel_1"),
            sentinel2 = parseSentinel("sentinel_2")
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

