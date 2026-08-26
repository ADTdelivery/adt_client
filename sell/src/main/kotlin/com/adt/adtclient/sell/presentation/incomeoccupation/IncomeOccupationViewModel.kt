package com.adt.adtclient.sell.presentation.incomeoccupation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryDataDto
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryRawUseCase
import com.adt.adtclient.sell.domain.usecase.UpdateExpedienteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class IncomeDocumentState(
    val key: String,
    val label: String,
    val present: Boolean,
    val state: String,
    val obs: String?
)

data class IncomeOccupationUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val expedienteId: Int = 0,
    val occupation: String? = null,
    val incomeDocs: List<IncomeDocumentState> = emptyList(),
    val gananciaDiariaMensual: String = "",
    val tiempoTrabajando: String = "",
    val motoEmpresa: String = "",
    val motoPropiedad: String? = null,
    val motoPropiedadLabel: String? = null,
    val gananciaDiariaMensualNo: String = "",
    val tiempoTrabajandoNo: String = "",
    val pendingFields: Map<String, Any> = emptyMap(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class IncomeOccupationViewModel(
    private val expedienteId: Int,
    private val asesoraId: Int,
    private val getSummaryRawUseCase: GetExpedienteSummaryRawUseCase,
    private val updateExpedienteUseCase: UpdateExpedienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(IncomeOccupationUiState(expedienteId = expedienteId))
    val uiState: StateFlow<IncomeOccupationUiState> = _uiState.asStateFlow()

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

    private fun mapDtoToState(dto: ExpedienteSummaryDataDto): IncomeOccupationUiState {
        val ingresos = dto.ingresos
        val occupation = dto.meta.cliente.ocupacion
        val isMoto = occupation?.lowercase()?.contains("mototaxi") == true

        val motoDocs = listOfNotNull(
            ingresos?.fotoMoto?.let { IncomeDocumentState("foto_moto", "Foto Moto", it.present, it.state, it.obs) },
            ingresos?.fotoSoat?.let { IncomeDocumentState("foto_soat", "Foto SOAT", it.present, it.state, it.obs) },
            ingresos?.fotoTarjetaFrente?.let { IncomeDocumentState("foto_tarjeta_propiedad_frente", "Tarjeta Propiedad Frente", it.present, it.state, it.obs) },
            ingresos?.fotoTarjetaReverso?.let { IncomeDocumentState("foto_tarjeta_propiedad_reverso", "Tarjeta Propiedad Reverso", it.present, it.state, it.obs) }
        )

        val otherDocs = listOfNotNull(
            ingresos?.fotoLugarTrabajo?.let { IncomeDocumentState("foto_lugar_trabajo", "Foto Lugar de Trabajo", it.present, it.state, it.obs) },
            ingresos?.fotoLugarNegocio?.let { IncomeDocumentState("foto_lugar_negocio", "Foto Lugar de Negocio", it.present, it.state, it.obs) },
            ingresos?.fotoBoletas?.let { IncomeDocumentState("foto_boletas", "Foto Boletas", it.present, it.state, it.obs) },
            ingresos?.fotoEstadoCuenta?.let { IncomeDocumentState("foto_estado_cuenta", "Foto Estado de Cuenta", it.present, it.state, it.obs) }
        )

        fun parseField(value: Any?): String = when (value) {
            is String -> value
            else -> value?.toString().orEmpty()
        }

        return IncomeOccupationUiState(
            expedienteId = dto.meta.expedienteId,
            isLoading = false,
            occupation = occupation,
            incomeDocs = if (isMoto) motoDocs else otherDocs,
            gananciaDiariaMensual = parseField(ingresos?.gananciaDiariaMensual?.value),
            tiempoTrabajando = parseField(ingresos?.tiempoTrabajando?.value),
            motoEmpresa = parseField(ingresos?.motoEmpresa?.value),
            motoPropiedad = parseField(ingresos?.motoPropiedad?.value).ifBlank { null },
            motoPropiedadLabel = ingresos?.motoPropiedad?.label,
            gananciaDiariaMensualNo = parseField(ingresos?.gananciaDiariaMensualNo?.value),
            tiempoTrabajandoNo = parseField(ingresos?.tiempoTrabajandoNo?.value),
            pendingFields = emptyMap()
        )
    }

    fun onFieldChanged(field: String, value: Any) {
        val pending = _uiState.value.pendingFields.toMutableMap()
        pending[field] = value

        _uiState.value = when (field) {
            "ganancia_diaria_mensual" -> _uiState.value.copy(gananciaDiariaMensual = value as String, pendingFields = pending)
            "tiempo_trabajando" -> _uiState.value.copy(tiempoTrabajando = value as String, pendingFields = pending)
            "moto_empresa" -> _uiState.value.copy(motoEmpresa = value as String, pendingFields = pending)
            "moto_propiedad" -> _uiState.value.copy(
                motoPropiedad = value as String,
                motoPropiedadLabel = if (value == "propia") "Propia" else "Alquilada",
                pendingFields = pending
            )
            "ganancia_diaria_mensual_no" -> _uiState.value.copy(gananciaDiariaMensualNo = value as String, pendingFields = pending)
            "tiempo_trabajando_no" -> _uiState.value.copy(tiempoTrabajandoNo = value as String, pendingFields = pending)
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

