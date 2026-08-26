package com.adt.adtclient.sell.presentation.domiciliovivienda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryDataDto
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryRawUseCase
import com.adt.adtclient.sell.domain.usecase.UpdateExpedienteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ViviendaDocumentState(
    val key: String,
    val label: String,
    val present: Boolean,
    val state: String,
    val obs: String?
)

data class DomicilioViviendaUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val expedienteId: Int = 0,
    val viviendaDocs: List<ViviendaDocumentState> = emptyList(),
    val tipoVivienda: String? = null,
    val tipoViviendaLabel: String? = null,
    val tiempoViviendo: String = "",
    val propietarioContacto: String = "",
    val pendingFields: Map<String, Any> = emptyMap(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class DomicilioViviendaViewModel(
    private val expedienteId: Int,
    private val asesoraId: Int,
    private val getSummaryRawUseCase: GetExpedienteSummaryRawUseCase,
    private val updateExpedienteUseCase: UpdateExpedienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DomicilioViviendaUiState(expedienteId = expedienteId))
    val uiState: StateFlow<DomicilioViviendaUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = getSummaryRawUseCase(asesoraId)

            result.fold(
                onSuccess = { summaryList ->
                    val data = summaryList.find { it.meta.expedienteId == expedienteId }
                    if (data == null) {
                        _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Expediente no encontrado")
                    } else {
                        _uiState.value = mapDtoToState(data)
                    }
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = error.message)
                }
            )
        }
    }

    private fun mapDtoToState(dto: ExpedienteSummaryDataDto): DomicilioViviendaUiState {
        val vivienda = dto.vivienda

        val docs = listOfNotNull(
            vivienda?.fotoUbicacionActual?.let {
                ViviendaDocumentState("foto_ubicacion_actual", "Foto Ubicación Actual", it.present, it.state, it.obs)
            },
            vivienda?.fotoFachadaDomicilio?.let {
                ViviendaDocumentState("foto_fachada_domicilio", "Foto Fachada Domicilio", it.present, it.state, it.obs)
            },
            vivienda?.fotoContratoAlquiler?.let {
                ViviendaDocumentState("foto_contrato_alquiler", "Contrato de Alquiler", it.present, it.state, it.obs)
            }
        )

        fun parseField(value: Any?): String = when (value) {
            is String -> value
            else -> value?.toString().orEmpty()
        }

        return DomicilioViviendaUiState(
            expedienteId = dto.meta.expedienteId,
            isLoading = false,
            viviendaDocs = docs,
            tipoVivienda = parseField(vivienda?.tipoVivienda?.value).ifBlank { null },
            tipoViviendaLabel = vivienda?.tipoVivienda?.label,
            tiempoViviendo = parseField(vivienda?.tiempoViviendo?.value),
            propietarioContacto = parseField(vivienda?.propietarioContacto?.value),
            pendingFields = emptyMap()
        )
    }

    fun onFieldChanged(field: String, value: Any) {
        val pending = _uiState.value.pendingFields.toMutableMap()
        pending[field] = value

        _uiState.value = when (field) {
            "tipo_vivienda" -> {
                val selected = value as String
                if (selected != "alquilada") {
                    pending.remove("propietario_contacto")
                }
                _uiState.value.copy(
                    tipoVivienda = selected,
                    tipoViviendaLabel = when (selected) {
                        "alquilada" -> "Alquilada"
                        "propia" -> "Propia"
                        "familiar" -> "Familiar"
                        else -> null
                    },
                    propietarioContacto = if (selected == "alquilada") _uiState.value.propietarioContacto else "",
                    pendingFields = pending
                )
            }
            "tiempo_viviendo" -> _uiState.value.copy(tiempoViviendo = value as String, pendingFields = pending)
            "propietario_contacto" -> _uiState.value.copy(propietarioContacto = value as String, pendingFields = pending)
            else -> _uiState.value.copy(pendingFields = pending)
        }
    }

    fun onUploadDocument(field: String, base64: String) {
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

    fun onSaveFields() {
        viewModelScope.launch {
            if (_uiState.value.pendingFields.isEmpty()) {
                _uiState.value = _uiState.value.copy(errorMessage = "No hay cambios para guardar")
                return@launch
            }

            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, successMessage = null)
            val result = updateExpedienteUseCase(expedienteId, _uiState.value.pendingFields)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isSaving = false, successMessage = "Campos guardados con éxito")
                    loadData()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = error.message)
                }
            )
        }
    }
}

