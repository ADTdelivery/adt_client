package com.adt.adtclient.sell.presentation.filerequirements

import com.adt.adtclient.sell.domain.model.*

data class FileRequirementsUiState(
    // Cliente info
    val partnerId: Int = 0,
    val partnerName: String = "",
    val odooId: String = "",
    val nationality: String? = null,
    val occupation: String? = null,

    // Vehículo info
    val vehicle: Vehicle? = null,

    // Documentos organizados por sección
    val section1Documents: List<DocumentRequirement> = emptyList(), // Identidad
    val section2Documents: List<DocumentRequirement> = emptyList(), // Sentinel
    val section3Documents: List<DocumentRequirement> = emptyList(), // Ingresos
    val section4Documents: List<DocumentRequirement> = emptyList(), // Vivienda

    // 3. Datos de Ingresos de Trabajo - MOTOTAXISTA
    val gananciaDiariaMensual: String = "",
    val tiempoTrabajando: String = "",
    val motoEmpresa: String = "",
    val motoPropiedad: MotoOwnership? = null,

    // 3. Datos de Ingresos de Trabajo - NO MOTOTAXISTA
    val gananciaDiariaMensualNo: String = "",
    val tiempoTrabajandoNo: String = "",

    // 4. Datos de Ubicación y Vivienda
    val tipoVivienda: HousingType? = null,
    val propietarioContacto: String = "",
    val tiempoViviendo: String = "",

    // 5. Referencias Personales
    val ref1Name: String = "",
    val ref1Phone: String = "",
    val ref1Vinculo: ReferenceRelation? = null,

    val ref2Name: String = "",
    val ref2Phone: String = "",
    val ref2Vinculo: ReferenceRelation? = null,

    val ref3Name: String = "",
    val ref3Phone: String = "",
    val ref3Vinculo: ReferenceRelation? = null,

    val ref4Name: String = "",
    val ref4Phone: String = "",
    val ref4Vinculo: ReferenceRelation? = null,

    // 5. Referencias Personales (mínimo 2, máximo 4)
    val referencias: List<PersonalReference> = listOf(
        PersonalReference(),
        PersonalReference()
    ),

    // Estado de progreso
    val uploadedCount: Int = 0,
    val requiredCount: Int = 0,
    val canContinue: Boolean = false,
    val isSyncing: Boolean = false,
    val errorMessage: String? = null,
    val expedienteId: Int? = null
) {
    val allDocuments: List<DocumentRequirement>
        get() = section1Documents + section2Documents + section3Documents + section4Documents

    val progressPercentage: Float
        get() = if (requiredCount > 0) uploadedCount.toFloat() / requiredCount.toFloat() else 0f

    val remainingFiles: Int
        get() = requiredCount - uploadedCount
}
