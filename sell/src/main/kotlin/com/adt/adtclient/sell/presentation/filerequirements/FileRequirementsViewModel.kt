package com.adt.adtclient.sell.presentation.filerequirements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.domain.model.*
import com.adt.adtclient.sell.domain.usecase.CreateExpedienteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import android.util.Base64

class FileRequirementsViewModel(
    private val partnerId: Int,
    private val partnerName: String,
    private val vehicleId: Int,
    private val nationality: String?,
    private val occupation: String?,
    private val asesoraId: Int,
    private val createExpedienteUseCase: CreateExpedienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        FileRequirementsUiState(
            partnerId = partnerId,
            partnerName = partnerName,
            odooId = "OD-$partnerId",
            nationality = nationality,
            occupation = occupation,
            vehicle = VehicleInventory.vehicles.find { it.id == vehicleId }
        )
    )
    val uiState: StateFlow<FileRequirementsUiState> = _uiState.asStateFlow()

    init {
        loadDocumentRequirements()
    }

    private fun loadDocumentRequirements() {
        // 📂 1. DOCUMENTOS DE IDENTIDAD
        val section1Docs = mutableListOf<DocumentRequirement>()

        if (nationality?.lowercase()?.contains("peruano") == true ||
            nationality?.lowercase()?.contains("peruana") == true) {
            // DNI para peruanos - OBLIGATORIO
            section1Docs.add(DocumentRequirement(
                type = DocumentType.DNI_FRONT,
                title = "1.1 DNI - Anverso",
                description = "Foto clara del frente del DNI",
                icon = "🪪",
                isRequired = true  // ✅ OBLIGATORIO
            ))
            section1Docs.add(DocumentRequirement(
                type = DocumentType.DNI_BACK,
                title = "1.2 DNI - Reverso",
                description = "Foto clara del reverso del DNI",
                icon = "🪪",
                isRequired = true  // ✅ OBLIGATORIO
            ))
        } else {
            // Documentos para extranjeros - OBLIGATORIOS
            section1Docs.add(DocumentRequirement(
                type = DocumentType.CE_FRONT,
                title = "1.1 Carnet de Extranjería - Frente",
                description = "Foto clara del frente",
                icon = "🪪",
                isRequired = true  // ✅ OBLIGATORIO
            ))
            section1Docs.add(DocumentRequirement(
                type = DocumentType.CE_BACK,
                title = "1.2 Carnet de Extranjería - Reverso",
                description = "Foto clara del reverso",
                icon = "🪪",
                isRequired = true  // ✅ OBLIGATORIO
            ))
            section1Docs.add(DocumentRequirement(
                type = DocumentType.PASSPORT_FRONT,
                title = "1.3 Pasaporte - Anverso",
                description = "Página principal del pasaporte",
                icon = "📘",
                isRequired = true  // ✅ OBLIGATORIO
            ))
            section1Docs.add(DocumentRequirement(
                type = DocumentType.PASSPORT_BACK,
                title = "1.4 Pasaporte - Reverso",
                description = "Reverso del pasaporte",
                icon = "📘",
                isRequired = true  // ✅ OBLIGATORIO
            ))
        }

        // Documentos opcionales de identidad
        section1Docs.add(DocumentRequirement(
            type = DocumentType.DRIVER_LICENSE,
            title = "1.${section1Docs.size + 1} Licencia de Conducir",
            description = "Frente y reverso fotos claras (Opcional)",
            icon = "🚗",
            isRequired = false  // ⚪ OPCIONAL
        ))
        section1Docs.add(DocumentRequirement(
            type = DocumentType.UTILITY_BILL,
            title = "1.${section1Docs.size + 1} Recibo de Luz o Agua",
            description = "Últimos 2 meses (Opcional)",
            icon = "💡",
            isRequired = false  // ⚪ OPCIONAL
        ))

        // 📊 2. INFORMACIÓN SENTINEL - OPCIONAL
        val section2Docs = listOf(
            DocumentRequirement(
                type = DocumentType.SENTINEL_SCORE,
                title = "2.1 Sentinel - Score Crediticio",
                description = "Reporte de score crediticio (Opcional)",
                icon = "📊",
                isRequired = false  // ⚪ OPCIONAL
            ),
            DocumentRequirement(
                type = DocumentType.SENTINEL_DEBTS,
                title = "2.2 Sentinel - Deudas/Servicios",
                description = "Reporte de deudas y servicios (Opcional)",
                icon = "📊",
                isRequired = false  // ⚪ OPCIONAL
            )
        )

        // 🧑‍🔧 3. INGRESOS DE TRABAJO - OPCIONAL
        val section3Docs = mutableListOf<DocumentRequirement>()

        if (occupation?.lowercase()?.contains("mototaxi") == true) {
            // Documentos para mototaxistas - OPCIONALES
            section3Docs.add(DocumentRequirement(
                type = DocumentType.PHOTO_ON_MOTO,
                title = "3.1 Foto en la Moto",
                description = "Foto del cliente con su mototaxi (Opcional)",
                icon = "🏍️",
                isRequired = false  // ⚪ OPCIONAL
            ))
            section3Docs.add(DocumentRequirement(
                type = DocumentType.SOAT,
                title = "3.2 SOAT",
                description = "Seguro obligatorio (Opcional)",
                icon = "📄",
                isRequired = false  // ⚪ OPCIONAL
            ))
            section3Docs.add(DocumentRequirement(
                type = DocumentType.PROPERTY_CARD_FRONT,
                title = "3.3 Tarjeta de Propiedad - Frente",
                description = "Frente de la tarjeta de propiedad (Opcional)",
                icon = "🎫",
                isRequired = false  // ⚪ OPCIONAL
            ))
            section3Docs.add(DocumentRequirement(
                type = DocumentType.PROPERTY_CARD_BACK,
                title = "3.4 Tarjeta de Propiedad - Reverso",
                description = "Reverso de la tarjeta de propiedad (Opcional)",
                icon = "🎫",
                isRequired = false  // ⚪ OPCIONAL
            ))
        } else {
            // Documentos para no mototaxistas - OPCIONALES
            section3Docs.add(DocumentRequirement(
                type = DocumentType.WORKPLACE_PHOTO,
                title = "3.1 Lugar de Trabajo",
                description = "Foto del lugar de trabajo (Opcional)",
                icon = "🏢",
                isRequired = false  // ⚪ OPCIONAL
            ))
            section3Docs.add(DocumentRequirement(
                type = DocumentType.BUSINESS_PHOTO,
                title = "3.2 Lugar del Negocio",
                description = "Foto del negocio - si aplica (Opcional)",
                icon = "🏪",
                isRequired = false  // ⚪ OPCIONAL
            ))
            section3Docs.add(DocumentRequirement(
                type = DocumentType.PAYSLIPS,
                title = "3.3 Boletas/Contrato/Recibos",
                description = "Documentación laboral (Opcional)",
                icon = "📑",
                isRequired = false  // ⚪ OPCIONAL
            ))
            section3Docs.add(DocumentRequirement(
                type = DocumentType.BANK_STATEMENT,
                title = "3.4 Estado de Cuenta",
                description = "Estado de cuenta bancario reciente (Opcional)",
                icon = "🏦",
                isRequired = false  // ⚪ OPCIONAL
            ))
        }

        // 🏠 4. UBICACIÓN Y VIVIENDA - OPCIONAL
        val section4Docs = mutableListOf(
            DocumentRequirement(
                type = DocumentType.CURRENT_LOCATION,
                title = "4.1 Ubicación Actual",
                description = "GPS/Ubicación de la residencia (Opcional)",
                icon = "📍",
                isRequired = false  // ⚪ OPCIONAL
            ),
            DocumentRequirement(
                type = DocumentType.HOUSE_FACADE,
                title = "4.2 Fachada del Domicilio",
                description = "Foto de la fachada con el cliente presente (Opcional)",
                icon = "🏡",
                isRequired = false  // ⚪ OPCIONAL
            )
        )

        val totalRequired = section1Docs.count { it.isRequired } +
                           section2Docs.count { it.isRequired } +
                           section3Docs.count { it.isRequired } +
                           section4Docs.count { it.isRequired }

        _uiState.value = _uiState.value.copy(
            section1Documents = section1Docs,
            section2Documents = section2Docs,
            section3Documents = section3Docs,
            section4Documents = section4Docs,
            requiredCount = totalRequired
        )
    }

    fun onDocumentUploaded(documentType: DocumentType, imagePath: String) {
        val updatedSection1 = updateDocumentStatus(_uiState.value.section1Documents, documentType, imagePath)
        val updatedSection2 = updateDocumentStatus(_uiState.value.section2Documents, documentType, imagePath)
        val updatedSection3 = updateDocumentStatus(_uiState.value.section3Documents, documentType, imagePath)
        val updatedSection4 = updateDocumentStatus(_uiState.value.section4Documents, documentType, imagePath)

        val allDocs = updatedSection1 + updatedSection2 + updatedSection3 + updatedSection4
        val uploadedCount = allDocs.count { it.status == DocumentStatus.UPLOADED && it.isRequired }

        _uiState.value = _uiState.value.copy(
            section1Documents = updatedSection1,
            section2Documents = updatedSection2,
            section3Documents = updatedSection3,
            section4Documents = updatedSection4,
            uploadedCount = uploadedCount,
            canContinue = uploadedCount >= _uiState.value.requiredCount
        )
    }

    private fun updateDocumentStatus(
        docs: List<DocumentRequirement>,
        type: DocumentType,
        path: String
    ): List<DocumentRequirement> {
        return docs.map { doc ->
            if (doc.type == type) {
                doc.copy(status = DocumentStatus.UPLOADED, imagePath = path)
            } else {
                doc
            }
        }
    }

    fun onHousingTypeChanged(type: HousingType) {
        _uiState.value = _uiState.value.copy(tipoVivienda = type)

        val currentSection4 = _uiState.value.section4Documents.toMutableList()
        val hasRentalDoc = currentSection4.any { it.type == DocumentType.RENTAL_CONTRACT }

        if (type == HousingType.ALQUILADA) {
            // Si es alquilada, agregar documento de contrato si no existe
            if (!hasRentalDoc) {
                currentSection4.add(DocumentRequirement(
                    type = DocumentType.RENTAL_CONTRACT,
                    title = "4.3 Contrato de Alquiler",
                    description = "Contrato o autorización del propietario (Opcional)",
                    icon = "📝",
                    isRequired = false  // ⚪ OPCIONAL
                ))
                _uiState.value = _uiState.value.copy(
                    section4Documents = currentSection4
                )
            }
        } else {
            // Si NO es alquilada (Propia o Familiar), eliminar documento de contrato
            if (hasRentalDoc) {
                currentSection4.removeAll { it.type == DocumentType.RENTAL_CONTRACT }

                // Recalcular uploadedCount excluyendo el documento eliminado
                val allDocs = _uiState.value.section1Documents +
                             _uiState.value.section2Documents +
                             _uiState.value.section3Documents +
                             currentSection4
                val uploadedCount = allDocs.count { it.status == DocumentStatus.UPLOADED && it.isRequired }

                _uiState.value = _uiState.value.copy(
                    section4Documents = currentSection4,
                    uploadedCount = uploadedCount,
                    canContinue = uploadedCount >= _uiState.value.requiredCount
                )
            }
        }
    }

    fun onMotoOwnershipChanged(ownership: MotoOwnership) {
        _uiState.value = _uiState.value.copy(motoPropiedad = ownership)
    }

    fun onReferenceChanged(index: Int, reference: PersonalReference) {
        val updatedRefs = _uiState.value.referencias.toMutableList()
        if (index < updatedRefs.size) {
            updatedRefs[index] = reference
            _uiState.value = _uiState.value.copy(referencias = updatedRefs)
        }
    }

    fun addReference() {
        if (_uiState.value.referencias.size < 4) {
            val updatedRefs = _uiState.value.referencias.toMutableList()
            updatedRefs.add(PersonalReference())
            _uiState.value = _uiState.value.copy(referencias = updatedRefs)
        }
    }

    fun onTextFieldChanged(field: String, value: String) {
        _uiState.value = when (field) {
            "ganancia_diaria_mensual" -> _uiState.value.copy(gananciaDiariaMensual = value)
            "tiempo_trabajando" -> _uiState.value.copy(tiempoTrabajando = value)
            "moto_empresa" -> _uiState.value.copy(motoEmpresa = value)
            "ganancia_diaria_mensual_no" -> _uiState.value.copy(gananciaDiariaMensualNo = value)
            "tiempo_trabajando_no" -> _uiState.value.copy(tiempoTrabajandoNo = value)
            "propietario_contacto" -> _uiState.value.copy(propietarioContacto = value)
            "tiempo_viviendo" -> _uiState.value.copy(tiempoViviendo = value)
            "ref_1_name" -> _uiState.value.copy(ref1Name = value)
            "ref_1_phone" -> _uiState.value.copy(ref1Phone = value)
            "ref_2_name" -> _uiState.value.copy(ref2Name = value)
            "ref_2_phone" -> _uiState.value.copy(ref2Phone = value)
            "ref_3_name" -> _uiState.value.copy(ref3Name = value)
            "ref_3_phone" -> _uiState.value.copy(ref3Phone = value)
            "ref_4_name" -> _uiState.value.copy(ref4Name = value)
            "ref_4_phone" -> _uiState.value.copy(ref4Phone = value)
            else -> _uiState.value
        }
    }

    fun onRef1VinculoChanged(vinculo: ReferenceRelation) {
        _uiState.value = _uiState.value.copy(ref1Vinculo = vinculo)
    }

    fun onRef2VinculoChanged(vinculo: ReferenceRelation) {
        _uiState.value = _uiState.value.copy(ref2Vinculo = vinculo)
    }

    fun onRef3VinculoChanged(vinculo: ReferenceRelation) {
        _uiState.value = _uiState.value.copy(ref3Vinculo = vinculo)
    }

    fun onRef4VinculoChanged(vinculo: ReferenceRelation) {
        _uiState.value = _uiState.value.copy(ref4Vinculo = vinculo)
    }

    fun onSaveAndContinue() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSyncing = true, errorMessage = null)

            try {
                // Preparar documentos map - CONVERTIR A BASE64
                val documents = mutableMapOf<String, String?>()
                _uiState.value.allDocuments.forEach { doc ->
                    doc.imagePath?.let { path ->
                        // Convertir imagen a Base64
                        val base64String = convertImageToBase64(path)
                        documents[doc.type.apiFieldName] = base64String
                    }
                }

                // Preparar datos adicionales
                val additionalData = mutableMapOf<String, String?>()

                // Datos de mototaxista
                if (_uiState.value.gananciaDiariaMensual.isNotBlank()) {
                    additionalData["ganancia_diaria_mensual"] = _uiState.value.gananciaDiariaMensual
                }
                if (_uiState.value.tiempoTrabajando.isNotBlank()) {
                    additionalData["tiempo_trabajando"] = _uiState.value.tiempoTrabajando
                }
                if (_uiState.value.motoEmpresa.isNotBlank()) {
                    additionalData["moto_empresa"] = _uiState.value.motoEmpresa
                }
                _uiState.value.motoPropiedad?.let {
                    additionalData["moto_propiedad"] = it.name.lowercase()
                }

                // Datos de no mototaxista
                if (_uiState.value.gananciaDiariaMensualNo.isNotBlank()) {
                    additionalData["ganancia_diaria_mensual_no"] = _uiState.value.gananciaDiariaMensualNo
                }
                if (_uiState.value.tiempoTrabajandoNo.isNotBlank()) {
                    additionalData["tiempo_trabajando_no"] = _uiState.value.tiempoTrabajandoNo
                }

                // Datos de vivienda
                _uiState.value.tipoVivienda?.let {
                    additionalData["tipo_vivienda"] = it.name.lowercase()
                }
                if (_uiState.value.propietarioContacto.isNotBlank()) {
                    additionalData["propietario_contacto"] = _uiState.value.propietarioContacto
                }
                if (_uiState.value.tiempoViviendo.isNotBlank()) {
                    additionalData["tiempo_viviendo"] = _uiState.value.tiempoViviendo
                }

                // Referencias personales
                // Incluir referencia 1 si está completa
                if (_uiState.value.ref1Name.isNotBlank() &&
                    _uiState.value.ref1Phone.isNotBlank() &&
                    _uiState.value.ref1Vinculo != null) {
                    additionalData["ref_1_name"] = _uiState.value.ref1Name
                    additionalData["ref_1_phone"] = _uiState.value.ref1Phone
                    additionalData["ref_1_vinculo"] = _uiState.value.ref1Vinculo!!.name.lowercase()
                }

                // Incluir referencia 2 si está completa
                if (_uiState.value.ref2Name.isNotBlank() &&
                    _uiState.value.ref2Phone.isNotBlank() &&
                    _uiState.value.ref2Vinculo != null) {
                    additionalData["ref_2_name"] = _uiState.value.ref2Name
                    additionalData["ref_2_phone"] = _uiState.value.ref2Phone
                    additionalData["ref_2_vinculo"] = _uiState.value.ref2Vinculo!!.name.lowercase()
                }

                // Incluir referencia 3 si está completa
                if (_uiState.value.ref3Name.isNotBlank() &&
                    _uiState.value.ref3Phone.isNotBlank() &&
                    _uiState.value.ref3Vinculo != null) {
                    additionalData["ref_3_name"] = _uiState.value.ref3Name
                    additionalData["ref_3_phone"] = _uiState.value.ref3Phone
                    additionalData["ref_3_vinculo"] = _uiState.value.ref3Vinculo!!.name.lowercase()
                }

                // Incluir referencia 4 si está completa
                if (_uiState.value.ref4Name.isNotBlank() &&
                    _uiState.value.ref4Phone.isNotBlank() &&
                    _uiState.value.ref4Vinculo != null) {
                    additionalData["ref_4_name"] = _uiState.value.ref4Name
                    additionalData["ref_4_phone"] = _uiState.value.ref4Phone
                    additionalData["ref_4_vinculo"] = _uiState.value.ref4Vinculo!!.name.lowercase()
                }

                // Incluir referencias adicionales (sistema anterior)
                _uiState.value.referencias.forEachIndexed { index, ref ->
                    if (ref.name.isNotBlank()) {
                        val num = index + 5 // Empezar desde ref_5 si ya existen ref_1 a ref_4
                        additionalData["ref_${num}_name"] = ref.name
                        additionalData["ref_${num}_phone"] = ref.phone
                        additionalData["ref_${num}_vinculo"] = ref.relation.name.lowercase()
                    }
                }

                // Determinar el vehículo string
                val vehiculo = _uiState.value.vehicle?.let {
                    "moto_${it.model.lowercase()}_${it.motor.filter { c -> c.isDigit() }}"
                } ?: "moto_deluxe_200"

                // Llamar al servicio
                val result = createExpedienteUseCase(
                    clienteId = partnerId,
                    vehiculo = vehiculo,
                    asesoraId = asesoraId,
                    documents = documents,
                    additionalData = additionalData
                )

                result.fold(
                    onSuccess = { expedienteId ->
                        _uiState.value = _uiState.value.copy(
                            isSyncing = false,
                            expedienteId = expedienteId
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isSyncing = false,
                            errorMessage = error.message ?: "Error al crear expediente"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSyncing = false,
                    errorMessage = e.message ?: "Error desconocido"
                )
            }
        }
    }

    // Helper function to convert image file to Base64
    private fun convertImageToBase64(filePath: String): String? {
        return try {
            val file = File(filePath)
            if (!file.exists()) {
                return null
            }

            val bytes = file.readBytes()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
