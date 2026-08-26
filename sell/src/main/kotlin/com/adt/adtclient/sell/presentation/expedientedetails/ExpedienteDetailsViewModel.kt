package com.adt.adtclient.sell.presentation.expedientedetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.domain.model.Expediente
import com.adt.adtclient.sell.domain.model.ExpedienteState
import com.adt.adtclient.sell.domain.usecase.DownloadExpedientePdfUseCase
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryByAsesoraUseCase
import com.adt.adtclient.sell.domain.usecase.UpdateExpedienteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExpedienteDetailsViewModel(
    private val expedienteId: Int,
    private val asesoraId: Int,
    private val getExpedienteSummaryByAsesoraUseCase: GetExpedienteSummaryByAsesoraUseCase,
    private val updateExpedienteUseCase: UpdateExpedienteUseCase,
    private val downloadExpedientePdfUseCase: DownloadExpedientePdfUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpedienteDetailsUiState())
    val uiState: StateFlow<ExpedienteDetailsUiState> = _uiState.asStateFlow()

    init {
        loadExpediente()
    }

    private fun loadExpediente() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val result = getExpedienteSummaryByAsesoraUseCase(asesoraId)

            result.fold(
                onSuccess = { expedientes ->
                    val expediente = expedientes.find { it.id == expedienteId }
                    if (expediente != null) {
                        val isEditable = expediente.state == ExpedienteState.POR_REVISAR ||
                                       expediente.state == ExpedienteState.INCOMPLETO_EXPEDIENTE ||
                                       expediente.state == ExpedienteState.INCOMPLETO_FASE_FINAL

                        val missingFields = calculateMissingFields(expediente)

                        _uiState.value = _uiState.value.copy(
                            expediente = expediente,
                            isLoading = false,
                            isEditable = isEditable,
                            missingFields = missingFields
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Expediente no encontrado"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Error al cargar expediente"
                    )
                }
            )
        }
    }

    /**
     * Calcula los campos faltantes del expediente
     * Ignora el campo "missing" del backend
     */
    private fun calculateMissingFields(expediente: Expediente): List<String> {
        val missing = mutableListOf<String>()

        // Documentos de identidad según nacionalidad
        val isPeru = expediente.clienteNationality?.lowercase()?.contains("peru") == true

        if (isPeru) {
            if (!expediente.fotoDniFrentePresent) missing.add("foto_dni_frente")
            if (!expediente.fotoDniReversoPresent) missing.add("foto_dni_reverso")
        } else {
            if (!expediente.fotoCeFrentePresent) missing.add("foto_ce_frente")
            if (!expediente.fotoCeReversoPresent) missing.add("foto_ce_reverso")
            if (!expediente.fotoPasaporteFrentePresent) missing.add("foto_pasaporte_frente")
            if (!expediente.fotoPasaporteReversoPresent) missing.add("foto_pasaporte_reverso")
        }

        // Documentos de vivienda (opcional pero puede ser requerido)
        if (!expediente.fotoViviendaPresent) missing.add("foto_vivienda")
        if (!expediente.fotoUbicacionActualPresent) missing.add("foto_ubicacion_actual")
        if (!expediente.fotoFachadaDomicilioPresent) missing.add("foto_fachada_domicilio")

        // Referencias (verificar si todas están completas)
        if (expediente.ref1Name.isNullOrEmpty()) missing.add("referencia_1")
        if (expediente.ref2Name.isNullOrEmpty()) missing.add("referencia_2")
        if (expediente.ref3Name.isNullOrEmpty()) missing.add("referencia_3")
        if (expediente.ref4Name.isNullOrEmpty()) missing.add("referencia_4")

        return missing
    }

    fun onFieldChanged(fieldName: String, value: Any) {
        val currentFields = _uiState.value.updatedFields.toMutableMap()
        currentFields[fieldName] = value
        _uiState.value = _uiState.value.copy(updatedFields = currentFields)
    }

    fun onSaveChanges() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)

            val vals = if (_uiState.value.updatedFields.isEmpty()) {
                mapOf("state" to "por_revisar")
            } else {
                _uiState.value.updatedFields.toMap()
            }

            val result = updateExpedienteUseCase(expedienteId, vals)

            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Cambios guardados exitosamente",
                        updatedFields = mutableMapOf()
                    )
                    loadExpediente()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Error al guardar cambios"
                    )
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    fun onDownloadPdf() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDownloadingPdf = true, errorMessage = null)

            val result = downloadExpedientePdfUseCase(expedienteId)
            result.fold(
                onSuccess = { payload ->
                    _uiState.value = _uiState.value.copy(
                        isDownloadingPdf = false,
                        pdfToOpen = payload
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isDownloadingPdf = false,
                        errorMessage = error.message ?: "No se pudo descargar el PDF"
                    )
                }
            )
        }
    }

    fun onPdfHandled(message: String?, isError: Boolean = false) {
        _uiState.value = _uiState.value.copy(
            pdfToOpen = null,
            successMessage = if (isError) null else message,
            errorMessage = if (isError) message else null
        )
    }
}
