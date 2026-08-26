package com.adt.adtclient.sell.presentation.editexpediente

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.domain.model.ExpedienteState
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryRawUseCase
import com.adt.adtclient.sell.domain.usecase.UpdateExpedienteUseCase
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryDataDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado de cada documento
 */
data class DocumentState(
    val key: String,
    val label: String,
    val isPresent: Boolean,
    val state: String, // aceptado, observado, rechazado
    val observation: String?,
    val isRequired: Boolean = true
)

/**
 * Estado de una referencia
 */
data class ReferenciaState(
    val number: Int,
    val name: String?,
    val phone: String?,
    val vinculo: String?,
    val vinculoLabel: String?,
    val isComplete: Boolean
)

/**
 * UI State para EditExpedienteScreen
 */
data class EditExpedienteUiState(
    val expedienteId: Int = 0,
    val clienteName: String = "",
    val vehiculo: String = "",
    val nacionalidad: String? = null,
    val ocupacion: String? = null, // mototaxista, etc
    val state: ExpedienteState = ExpedienteState.INCOMPLETO_EXPEDIENTE,
    val progress: Int = 0,

    // Documentos de identidad
    val identityDocs: List<DocumentState> = emptyList(),

    // Licencia
    val licencia: DocumentState? = null,

    // Recibo
    val recibo: DocumentState? = null,

    // Sentinel
    val sentinelDocs: List<DocumentState> = emptyList(),

    // Ingresos
    val ingresosDocs: List<DocumentState> = emptyList(),

    // Campos de texto de ingresos - MOTOTAXISTA
    val gananciaDiariaMensual: String? = null,
    val tiempoTrabajando: String? = null,
    val motoEmpresa: String? = null,
    val motoPropiedad: String? = null,
    val motoPropiedadLabel: String? = null,

    // Campos de texto de ingresos - NO MOTOTAXISTA
    val gananciaDiariaMensualNo: String? = null,
    val tiempoTrabajandoNo: String? = null,

    // Vivienda
    val viviendaDocs: List<DocumentState> = emptyList(),

    // Campos de texto de vivienda
    val tipoVivienda: String? = null,
    val tipoViviendaLabel: String? = null,
    val tiempoViviendo: String? = null,
    val propietarioContacto: String? = null,

    // Referencias
    val referencias: List<ReferenciaState> = emptyList(),

    // Campos de texto de referencias (editables)
    val ref1Name: String = "",
    val ref1Phone: String = "",
    val ref1Vinculo: String? = null,
    val ref1VinculoLabel: String? = null,

    val ref2Name: String = "",
    val ref2Phone: String = "",
    val ref2Vinculo: String? = null,
    val ref2VinculoLabel: String? = null,

    val ref3Name: String = "",
    val ref3Phone: String = "",
    val ref3Vinculo: String? = null,
    val ref3VinculoLabel: String? = null,

    val ref4Name: String = "",
    val ref4Phone: String = "",
    val ref4Vinculo: String? = null,
    val ref4VinculoLabel: String? = null,

    // Estados
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    // Campos pendientes de actualizar
    val updatedFields: MutableMap<String, Any> = mutableMapOf()
)

class EditExpedienteViewModel(
    private val expedienteId: Int,
    private val asesoraId: Int,
    private val getExpedienteSummaryRawUseCase: GetExpedienteSummaryRawUseCase,
    private val updateExpedienteUseCase: UpdateExpedienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditExpedienteUiState())
    val uiState: StateFlow<EditExpedienteUiState> = _uiState.asStateFlow()

    init {
        loadExpediente()
    }

    private fun loadExpediente() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val result = getExpedienteSummaryRawUseCase(asesoraId)

            result.fold(
                onSuccess = { expedientes ->
                    val summaryData = expedientes.find { it.meta.expedienteId == expedienteId }
                    if (summaryData != null) {
                        _uiState.value = parseSummaryToUiState(summaryData)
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

    private fun parseSummaryToUiState(summary: ExpedienteSummaryDataDto): EditExpedienteUiState {
        // Parsear documentos de identidad
        val identityDocs = mutableListOf<DocumentState>()
        summary.identity?.forEach { (key, value) ->
            val docMap = value as? Map<*, *>
            if (docMap != null) {
                identityDocs.add(
                    DocumentState(
                        key = key,
                        label = formatDocumentLabel(key),
                        isPresent = docMap["present"] as? Boolean ?: false,
                        state = docMap["state"] as? String ?: "aceptado",
                        observation = docMap["obs"] as? String
                    )
                )
            }
        }

        // Parsear licencia
        val licencia = summary.licencia?.let {
            DocumentState(
                key = "licencia",
                label = "Licencia de Conducir",
                isPresent = it.present,
                state = it.state,
                observation = it.obs
            )
        }

        // Parsear recibo
        val recibo = summary.recibo?.let {
            DocumentState(
                key = "recibo",
                label = "Recibo de Servicios",
                isPresent = it.present,
                state = it.state,
                observation = it.obs
            )
        }

        // Parsear sentinel
        val sentinelDocs = mutableListOf<DocumentState>()
        summary.sentinel?.forEach { (key, value) ->
            if (key.startsWith("sentinel_")) {
                val docMap = value as? Map<*, *>
                if (docMap != null) {
                    sentinelDocs.add(
                        DocumentState(
                            key = key,
                            label = formatDocumentLabel(key),
                            isPresent = docMap["present"] as? Boolean ?: false,
                            state = docMap["state"] as? String ?: "aceptado",
                            observation = docMap["obs"] as? String
                        )
                    )
                }
            }
        }

        // Parsear documentos de ingresos
        val ingresosDocs = mutableListOf<DocumentState>()
        summary.ingresos?.let { ing ->
            // Documentos mototaxista
            ing.fotoMoto?.let {
                ingresosDocs.add(
                    DocumentState(
                        key = "foto_moto",
                        label = "Foto Moto",
                        isPresent = it.present,
                        state = it.state,
                        observation = it.obs
                    )
                )
            }
            ing.fotoSoat?.let {
                ingresosDocs.add(
                    DocumentState(
                        key = "foto_soat",
                        label = "Foto SOAT",
                        isPresent = it.present,
                        state = it.state,
                        observation = it.obs
                    )
                )
            }
            ing.fotoTarjetaFrente?.let {
                ingresosDocs.add(
                    DocumentState(
                        key = "foto_tarjeta_propiedad_frente",
                        label = "Tarjeta Propiedad Frente",
                        isPresent = it.present,
                        state = it.state,
                        observation = it.obs
                    )
                )
            }
            ing.fotoTarjetaReverso?.let {
                ingresosDocs.add(
                    DocumentState(
                        key = "foto_tarjeta_propiedad_reverso",
                        label = "Tarjeta Propiedad Reverso",
                        isPresent = it.present,
                        state = it.state,
                        observation = it.obs
                    )
                )
            }
            // Documentos no mototaxista
            ing.fotoLugarTrabajo?.let {
                ingresosDocs.add(
                    DocumentState(
                        key = "foto_lugar_trabajo",
                        label = "Foto Lugar de Trabajo",
                        isPresent = it.present,
                        state = it.state,
                        observation = it.obs
                    )
                )
            }
            ing.fotoLugarNegocio?.let {
                ingresosDocs.add(
                    DocumentState(
                        key = "foto_lugar_negocio",
                        label = "Foto Lugar de Negocio",
                        isPresent = it.present,
                        state = it.state,
                        observation = it.obs
                    )
                )
            }
            ing.fotoBoletas?.let {
                ingresosDocs.add(
                    DocumentState(
                        key = "foto_boletas",
                        label = "Foto Boletas",
                        isPresent = it.present,
                        state = it.state,
                        observation = it.obs
                    )
                )
            }
            ing.fotoEstadoCuenta?.let {
                ingresosDocs.add(
                    DocumentState(
                        key = "foto_estado_cuenta",
                        label = "Foto Estado de Cuenta",
                        isPresent = it.present,
                        state = it.state,
                        observation = it.obs
                    )
                )
            }
        }

        // Parsear documentos de vivienda
        val viviendaDocs = mutableListOf<DocumentState>()
        summary.vivienda?.let { viv ->
            viv.fotoUbicacionActual?.let {
                viviendaDocs.add(
                    DocumentState(
                        key = "foto_ubicacion_actual",
                        label = "Foto Ubicación Actual",
                        isPresent = it.present,
                        state = it.state,
                        observation = it.obs
                    )
                )
            }
            viv.fotoFachadaDomicilio?.let {
                viviendaDocs.add(
                    DocumentState(
                        key = "foto_fachada_domicilio",
                        label = "Foto Fachada Domicilio",
                        isPresent = it.present,
                        state = it.state,
                        observation = it.obs
                    )
                )
            }
            viv.fotoContratoAlquiler?.let {
                viviendaDocs.add(
                    DocumentState(
                        key = "foto_contrato_alquiler",
                        label = "Contrato de Alquiler",
                        isPresent = it.present,
                        state = it.state,
                        observation = it.obs
                    )
                )
            }
        }

        // Parsear referencias
        val referencias = mutableListOf<ReferenciaState>()
        summary.referencias?.let { refs ->
            listOf(refs.ref1 to 1, refs.ref2 to 2, refs.ref3 to 3, refs.ref4 to 4).forEach { (ref, num) ->
                ref?.let {
                    val name = parseValue(it.name)
                    val phone = parseValue(it.phone)
                    referencias.add(
                        ReferenciaState(
                            number = num,
                            name = name,
                            phone = phone,
                            vinculo = parseValue(it.vinculo),
                            vinculoLabel = it.vinculoLabel,
                            isComplete = !name.isNullOrEmpty() && !phone.isNullOrEmpty()
                        )
                    )
                }
            }
        }

        return EditExpedienteUiState(
            expedienteId = summary.meta.expedienteId,
            clienteName = summary.meta.cliente.nombreCompleto,
            vehiculo = summary.ingresos?.vehiculo?.label ?: "",
            nacionalidad = summary.meta.cliente.nacionalidadLabel,
            ocupacion = summary.meta.cliente.ocupacion,
            state = ExpedienteState.fromString(summary.meta.state),
            progress = summary.progress,
            identityDocs = identityDocs,
            licencia = licencia,
            recibo = recibo,
            sentinelDocs = sentinelDocs,
            ingresosDocs = ingresosDocs,
            // Campos de texto de ingresos - MOTOTAXISTA
            gananciaDiariaMensual = parseFieldValue(summary.ingresos?.gananciaDiariaMensual?.value),
            tiempoTrabajando = parseFieldValue(summary.ingresos?.tiempoTrabajando?.value),
            motoEmpresa = parseFieldValue(summary.ingresos?.motoEmpresa?.value),
            motoPropiedad = parseFieldValue(summary.ingresos?.motoPropiedad?.value),
            motoPropiedadLabel = summary.ingresos?.motoPropiedad?.label,
            // Campos de texto de ingresos - NO MOTOTAXISTA
            gananciaDiariaMensualNo = parseFieldValue(summary.ingresos?.gananciaDiariaMensualNo?.value),
            tiempoTrabajandoNo = parseFieldValue(summary.ingresos?.tiempoTrabajandoNo?.value),
            viviendaDocs = viviendaDocs,
            // Campos de texto de vivienda
            tipoVivienda = parseFieldValue(summary.vivienda?.tipoVivienda?.value),
            tipoViviendaLabel = summary.vivienda?.tipoVivienda?.label,
            tiempoViviendo = parseFieldValue(summary.vivienda?.tiempoViviendo?.value),
            propietarioContacto = parseFieldValue(summary.vivienda?.propietarioContacto?.value),
            referencias = referencias,
            // Campos de texto de referencias (editables)
            ref1Name = parseFieldValue(summary.referencias?.ref1?.name) ?: "",
            ref1Phone = parseFieldValue(summary.referencias?.ref1?.phone) ?: "",
            ref1Vinculo = parseFieldValue(summary.referencias?.ref1?.vinculo),
            ref1VinculoLabel = summary.referencias?.ref1?.vinculoLabel,
            ref2Name = parseFieldValue(summary.referencias?.ref2?.name) ?: "",
            ref2Phone = parseFieldValue(summary.referencias?.ref2?.phone) ?: "",
            ref2Vinculo = parseFieldValue(summary.referencias?.ref2?.vinculo),
            ref2VinculoLabel = summary.referencias?.ref2?.vinculoLabel,
            ref3Name = parseFieldValue(summary.referencias?.ref3?.name) ?: "",
            ref3Phone = parseFieldValue(summary.referencias?.ref3?.phone) ?: "",
            ref3Vinculo = parseFieldValue(summary.referencias?.ref3?.vinculo),
            ref3VinculoLabel = summary.referencias?.ref3?.vinculoLabel,
            ref4Name = parseFieldValue(summary.referencias?.ref4?.name) ?: "",
            ref4Phone = parseFieldValue(summary.referencias?.ref4?.phone) ?: "",
            ref4Vinculo = parseFieldValue(summary.referencias?.ref4?.vinculo),
            ref4VinculoLabel = summary.referencias?.ref4?.vinculoLabel,
            isLoading = false
        ).also { state ->
            // DEBUG: Logs para verificar valores
            android.util.Log.d("EditExpedienteVM", "=== PARSED SUMMARY ===")
            android.util.Log.d("EditExpedienteVM", "ocupacion: '${summary.meta.cliente.ocupacion}'")
            android.util.Log.d("EditExpedienteVM", "gananciaDiariaMensual raw: '${summary.ingresos?.gananciaDiariaMensual?.value}'")
            android.util.Log.d("EditExpedienteVM", "gananciaDiariaMensual parsed: '${state.gananciaDiariaMensual}'")
            android.util.Log.d("EditExpedienteVM", "tiempoTrabajando raw: '${summary.ingresos?.tiempoTrabajando?.value}'")
            android.util.Log.d("EditExpedienteVM", "tiempoTrabajando parsed: '${state.tiempoTrabajando}'")
            android.util.Log.d("EditExpedienteVM", "motoEmpresa raw: '${summary.ingresos?.motoEmpresa?.value}'")
            android.util.Log.d("EditExpedienteVM", "motoEmpresa parsed: '${state.motoEmpresa}'")
            android.util.Log.d("EditExpedienteVM", "ingresosDocs count: ${state.ingresosDocs.size}")
        }
    }

    private fun formatDocumentLabel(key: String): String {
        return key.replace("_", " ")
            .split(" ")
            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
    }

    private fun parseValue(value: Any?): String? {
        return when (value) {
            is String -> value
            is Boolean -> if (value) null else null
            false -> null
            else -> null
        }
    }

    private fun parseFieldValue(value: Any?): String? {
        return when (value) {
            is String -> value
            is Boolean -> if (value) null else null
            false -> null
            else -> value?.toString()
        }
    }

    fun onDocumentUploaded(documentKey: String, base64: String) {
        val currentFields = _uiState.value.updatedFields.toMutableMap()
        currentFields[documentKey] = base64

        // Actualizar visualmente el documento como "presente"
        val updatedIdentityDocs = _uiState.value.identityDocs.map { doc ->
            if (doc.key == documentKey) {
                doc.copy(isPresent = true, state = "aceptado")
            } else doc
        }

        val updatedIngresosDocs = _uiState.value.ingresosDocs.map { doc ->
            if (doc.key == documentKey) {
                doc.copy(isPresent = true, state = "aceptado")
            } else doc
        }

        val updatedViviendaDocs = _uiState.value.viviendaDocs.map { doc ->
            if (doc.key == documentKey) {
                doc.copy(isPresent = true, state = "aceptado")
            } else doc
        }

        val updatedSentinelDocs = _uiState.value.sentinelDocs.map { doc ->
            if (doc.key == documentKey) {
                doc.copy(isPresent = true, state = "aceptado")
            } else doc
        }

        val updatedLicencia = _uiState.value.licencia?.let { doc ->
            if (doc.key == documentKey) {
                doc.copy(isPresent = true, state = "aceptado")
            } else doc
        }

        val updatedRecibo = _uiState.value.recibo?.let { doc ->
            if (doc.key == documentKey) {
                doc.copy(isPresent = true, state = "aceptado")
            } else doc
        }

        _uiState.value = _uiState.value.copy(
            updatedFields = currentFields,
            identityDocs = updatedIdentityDocs,
            ingresosDocs = updatedIngresosDocs,
            viviendaDocs = updatedViviendaDocs,
            sentinelDocs = updatedSentinelDocs,
            licencia = updatedLicencia,
            recibo = updatedRecibo
        )
    }

    fun onFieldChanged(fieldName: String, value: Any) {
        val currentFields = _uiState.value.updatedFields.toMutableMap()
        currentFields[fieldName] = value

        // Actualizar también el UiState para reflejar cambios visuales
        val updatedState = when (fieldName) {
            "ganancia_diaria_mensual" -> _uiState.value.copy(
                gananciaDiariaMensual = value as? String,
                updatedFields = currentFields
            )
            "tiempo_trabajando" -> _uiState.value.copy(
                tiempoTrabajando = value as? String,
                updatedFields = currentFields
            )
            "moto_empresa" -> _uiState.value.copy(
                motoEmpresa = value as? String,
                updatedFields = currentFields
            )
            "moto_propiedad" -> _uiState.value.copy(
                motoPropiedad = value as? String,
                motoPropiedadLabel = when(value) {
                    "propia" -> "Propia"
                    "alquilada" -> "Alquilada"
                    else -> null
                },
                updatedFields = currentFields
            )
            "ganancia_diaria_mensual_no" -> _uiState.value.copy(
                gananciaDiariaMensualNo = value as? String,
                updatedFields = currentFields
            )
            "tiempo_trabajando_no" -> _uiState.value.copy(
                tiempoTrabajandoNo = value as? String,
                updatedFields = currentFields
            )
            "tipo_vivienda" -> _uiState.value.copy(
                tipoVivienda = value as? String,
                tipoViviendaLabel = when(value) {
                    "alquilada" -> "Alquilada"
                    "propia" -> "Propia"
                    "familiar" -> "Familiar"
                    else -> null
                },
                updatedFields = currentFields
            )
            "tiempo_viviendo" -> _uiState.value.copy(
                tiempoViviendo = value as? String,
                updatedFields = currentFields
            )
            "propietario_contacto" -> _uiState.value.copy(
                propietarioContacto = value as? String,
                updatedFields = currentFields
            )
            // Referencias
            "ref_1_name" -> _uiState.value.copy(
                ref1Name = value as? String ?: "",
                updatedFields = currentFields
            )
            "ref_1_phone" -> _uiState.value.copy(
                ref1Phone = value as? String ?: "",
                updatedFields = currentFields
            )
            "ref_1_vinculo" -> _uiState.value.copy(
                ref1Vinculo = value as? String,
                ref1VinculoLabel = when(value) {
                    "familiar" -> "Familiar"
                    "amigo" -> "Amigo"
                    "colega" -> "Colega"
                    "otro" -> "Otro"
                    else -> null
                },
                updatedFields = currentFields
            )
            "ref_2_name" -> _uiState.value.copy(
                ref2Name = value as? String ?: "",
                updatedFields = currentFields
            )
            "ref_2_phone" -> _uiState.value.copy(
                ref2Phone = value as? String ?: "",
                updatedFields = currentFields
            )
            "ref_2_vinculo" -> _uiState.value.copy(
                ref2Vinculo = value as? String,
                ref2VinculoLabel = when(value) {
                    "familiar" -> "Familiar"
                    "amigo" -> "Amigo"
                    "colega" -> "Colega"
                    "otro" -> "Otro"
                    else -> null
                },
                updatedFields = currentFields
            )
            "ref_3_name" -> _uiState.value.copy(
                ref3Name = value as? String ?: "",
                updatedFields = currentFields
            )
            "ref_3_phone" -> _uiState.value.copy(
                ref3Phone = value as? String ?: "",
                updatedFields = currentFields
            )
            "ref_3_vinculo" -> _uiState.value.copy(
                ref3Vinculo = value as? String,
                ref3VinculoLabel = when(value) {
                    "familiar" -> "Familiar"
                    "amigo" -> "Amigo"
                    "colega" -> "Colega"
                    "otro" -> "Otro"
                    else -> null
                },
                updatedFields = currentFields
            )
            "ref_4_name" -> _uiState.value.copy(
                ref4Name = value as? String ?: "",
                updatedFields = currentFields
            )
            "ref_4_phone" -> _uiState.value.copy(
                ref4Phone = value as? String ?: "",
                updatedFields = currentFields
            )
            "ref_4_vinculo" -> _uiState.value.copy(
                ref4Vinculo = value as? String,
                ref4VinculoLabel = when(value) {
                    "familiar" -> "Familiar"
                    "amigo" -> "Amigo"
                    "colega" -> "Colega"
                    "otro" -> "Otro"
                    else -> null
                },
                updatedFields = currentFields
            )
            else -> _uiState.value.copy(updatedFields = currentFields)
        }

        _uiState.value = updatedState
    }

    fun onSaveChanges() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)

            val vals = _uiState.value.updatedFields.toMutableMap()

            if (vals.isEmpty()) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = "No hay cambios para guardar"
                )
                return@launch
            }

            // Agregar state: por_revisar para que el expediente sea revisado
            vals["state"] = "por_revisar"

            val result = updateExpedienteUseCase(expedienteId, vals)

            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Cambios guardados exitosamente",
                        updatedFields = mutableMapOf()
                    )
                    // Recargar expediente para mostrar datos actualizados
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
}
