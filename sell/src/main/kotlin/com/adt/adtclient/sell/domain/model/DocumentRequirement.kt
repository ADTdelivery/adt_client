package com.adt.adtclient.sell.domain.model

// Tipos de documentos organizados por sección según el backend
enum class DocumentType(val apiFieldName: String, val section: Int) {
    // 1. Documentos de Identidad - Peruanos
    DNI_FRONT("foto_dni_frente", 1),
    DNI_BACK("foto_dni_reverso", 1),

    // 1. Documentos de Identidad - Extranjeros
    CE_FRONT("foto_ce_frente", 1),
    CE_BACK("foto_ce_reverso", 1),
    PASSPORT_FRONT("foto_pasaporte_frente", 1),
    PASSPORT_BACK("foto_pasaporte_reverso", 1),

    // 1. Documentos adicionales (siempre requeridos)
    DRIVER_LICENSE("foto_licencia", 1),
    UTILITY_BILL("foto_recibo", 1),

    // 2. Información Sentinel
    SENTINEL_SCORE("foto_sentinel_1", 2),
    SENTINEL_DEBTS("foto_sentinel_2", 2),

    // 3. Ingresos de Trabajo - Mototaxista
    PHOTO_ON_MOTO("foto_moto", 3),
    SOAT("foto_soat", 3),
    PROPERTY_CARD_FRONT("foto_tarjeta_propiedad_frente", 3),
    PROPERTY_CARD_BACK("foto_tarjeta_propiedad_reverso", 3),

    // 3. Ingresos de Trabajo - No mototaxista
    WORKPLACE_PHOTO("foto_lugar_trabajo", 3),
    BUSINESS_PHOTO("foto_lugar_negocio", 3),
    PAYSLIPS("foto_boletas", 3),
    BANK_STATEMENT("foto_estado_cuenta", 3),

    // 4. Ubicación y Vivienda
    CURRENT_LOCATION("foto_ubicacion_actual", 4),
    HOUSE_FACADE("foto_fachada_domicilio", 4),
    RENTAL_CONTRACT("foto_contrato_alquiler", 4)
}

// Estado del documento
enum class DocumentStatus {
    REQUIRED,
    UPLOADED,
    OPTIONAL
}

// Modelo de documento
data class DocumentRequirement(
    val type: DocumentType,
    val title: String,
    val description: String,
    val icon: String, // Emoji o identificador de icono
    val status: DocumentStatus = DocumentStatus.REQUIRED,
    val imagePath: String? = null,
    val isRequired: Boolean = true
)

// Tipo de vivienda
enum class HousingType {
    ALQUILADA,
    PROPIA,
    FAMILIAR
}

// Tipo de propiedad de moto
enum class MotoOwnership {
    PROPIA,
    ALQUILADA
}

// Vínculo de referencia
enum class ReferenceRelation(val label: String) {
    FAMILIA("Familia"),
    AMIGO("Amigo"),
    COLEGA("Colega"),
    OTRO("Otro")
}

// Referencia personal
data class PersonalReference(
    val name: String = "",
    val phone: String = "",
    val relation: ReferenceRelation = ReferenceRelation.FAMILIA
)
