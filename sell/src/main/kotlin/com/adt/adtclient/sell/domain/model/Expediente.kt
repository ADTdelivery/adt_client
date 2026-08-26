package com.adt.adtclient.sell.domain.model

import java.text.SimpleDateFormat
import java.util.*

/**
 * Estado del expediente
 */
enum class ExpedienteState(val displayName: String, val color: Long) {
    POR_REVISAR("En Revisión", 0xFF10B981),                    // Verde
    INCOMPLETO_EXPEDIENTE("Documentos Faltantes - Expediente", 0xFFF59E0B),   // Amarillo/Naranja
    INCOMPLETO_FASE_FINAL("Documentos Faltantes - Final", 0xFFFF6B35),  // Naranja más fuerte
    COMPLETO("Aprobación Final", 0xFF3B82F6),                     // Azul
    APROBADO_SIN_DESEMBOLSO("Aprobado Sin Desembolso", 0xFF8B5CF6),  // Púrpura
    RECHAZADO("Rechazado", 0xFFEF4444);                          // Rojo

    companion object {
        fun fromString(value: String): ExpedienteState {
            return when (value.lowercase()) {
                "por_revisar" -> POR_REVISAR
                "incompleto_expediente" -> INCOMPLETO_EXPEDIENTE
                "incompleto_fase_final" -> INCOMPLETO_FASE_FINAL
                // Mantener compatibilidad con el antiguo "incompleto"
                "incompleto" -> INCOMPLETO_EXPEDIENTE
                "completo" -> COMPLETO
                "aprobado_sin_desembolso" -> APROBADO_SIN_DESEMBOLSO
                "rechazado" -> RECHAZADO
                else -> POR_REVISAR
            }
        }
    }

    fun isActive(): Boolean = this == POR_REVISAR || this == INCOMPLETO_EXPEDIENTE || this == INCOMPLETO_FASE_FINAL
    fun isHistory(): Boolean = this == COMPLETO || this == APROBADO_SIN_DESEMBOLSO || this == RECHAZADO
}

/**
 * Cliente asociado al expediente
 */
data class Cliente(
    val id: Int,
    val name: String,
    val documentNumber: String?,
    val nationality: String?,
    val nationalityLabel: String?,
    val occupation: String?,
    val occupationLabel: String?,
    val phone: String?,
    val mobile: String?,
    val email: String?,
    val street: String?,
    val city: String?,
    val stateId: String?,
    val maritalStatus: String?,
    val maritalStatusLabel: String? = null,
    val childrenCount: String?
)

/**
 * Asesora asociada al expediente
 */
data class Asesor(
    val id: Int,
    val name: String,
    val email: String?
)

/**
 * Modelo principal del expediente
 */
data class Expediente(
    val id: Int,
    val state: ExpedienteState,
    val clienteId: Cliente,
    val asesoraId: Asesor,
    val fecha: String,
    val fechaRechazo: String?,
    val motivoRechazo: String?,
    val vehiculo: String,
    val clienteNationality: String?,
    val clienteOccupation: String?,
    val missing: List<String>,

    // Documentos de identidad
    val fotoDniFrentePresent: Boolean,
    val fotoDniReversoPresent: Boolean,
    val fotoCeFrentePresent: Boolean,
    val fotoCeReversoPresent: Boolean,
    val fotoPasaporteFrentePresent: Boolean,
    val fotoPasaporteReversoPresent: Boolean,

    // Licencia de conducir
    val fotoLicenciaPresent: Boolean,

    // Recibos de servicios
    val fotoReciboPresent: Boolean,

    // Sentinel
    val fotoSentinel1Present: Boolean,
    val fotoSentinel2Present: Boolean,

    // Documentos de vivienda
    val fotoViviendaPresent: Boolean,
    val fotoUbicacionActualPresent: Boolean,
    val fotoFachadaDomicilioPresent: Boolean,
    val fotoContratoAlquilerPresent: Boolean,
    val tipoVivienda: String? = null,
    val tipoViviendaLabel: String? = null,
    val tiempoViviendo: String? = null,
    val propietarioContacto: String? = null,

    // Documentos de ingresos
    val fotoIngresosPresent: Boolean,
    val fotoMotoPresent: Boolean,
    val fotoSoatPresent: Boolean,
    val fotoTarjetaPropiedadFrentePresent: Boolean,
    val fotoTarjetaPropiedadReversoPresent: Boolean,
    val fotoLugarTrabajoPresent: Boolean,
    val fotoLugarNegocioPresent: Boolean,
    val fotoBoletasPresent: Boolean,
    val fotoEstadoCuentaPresent: Boolean,

    // Referencias
    val ref1Name: String?,
    val ref2Name: String?,
    val ref3Name: String?,
    val ref4Name: String?
) {
    /**
     * Nombre del display del cliente
     */
    val clienteName: String
        get() = clienteId.name

    /**
     * ID de Odoo formateado
     */
    val odooId: String
        get() = "OD-${id.toString().padStart(4, '0')}"

    /**
     * Nombre del vehículo formateado
     */
    val vehiculoFormatted: String
        get() = vehiculo.replace("moto_", "")
            .replace("_", " ")
            .split(" ")
            .joinToString(" ") { it.replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase() else c.toString() } }

    /**
     * Fecha formateada
     */
    val fechaFormatted: String
        get() {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                val date = inputFormat.parse(fecha)
                date?.let { outputFormat.format(it) } ?: fecha
            } catch (e: Exception) {
                fecha
            }
        }

    /**
     * Calcula el porcentaje de completitud
     */
    val completionPercentage: Int
        get() {
            val totalDocs = getTotalRequiredDocuments()
            if (totalDocs == 0) return 0

            val uploadedDocs = getUploadedDocuments()
            return ((uploadedDocs.toFloat() / totalDocs.toFloat()) * 100).toInt()
        }

    /**
     * Obtiene total de documentos requeridos según nacionalidad y ocupación
     */
    private fun getTotalRequiredDocuments(): Int {
        var total = 0

        // Documentos de identidad (obligatorios)
        if (clienteNationality?.lowercase()?.contains("peru") == true) {
            total += 2 // DNI anverso + reverso
        } else {
            total += 4 // CE anverso + reverso + Pasaporte anverso + reverso
        }

        // Otros documentos opcionales pero pueden ser requeridos
        // Para simplificar, contamos todos los documentos disponibles
        total += 15 // Aprox documentos opcionales

        return total
    }

    /**
     * Obtiene cantidad de documentos subidos
     */
    private fun getUploadedDocuments(): Int {
        var count = 0

        if (fotoDniFrentePresent) count++
        if (fotoDniReversoPresent) count++
        if (fotoCeFrentePresent) count++
        if (fotoCeReversoPresent) count++
        if (fotoPasaporteFrentePresent) count++
        if (fotoPasaporteReversoPresent) count++
        if (fotoLicenciaPresent) count++
        if (fotoViviendaPresent) count++
        if (fotoUbicacionActualPresent) count++
        if (fotoFachadaDomicilioPresent) count++
        if (fotoContratoAlquilerPresent) count++
        if (fotoIngresosPresent) count++
        if (fotoReciboPresent) count++
        if (fotoMotoPresent) count++
        if (fotoSoatPresent) count++
        if (fotoTarjetaPropiedadFrentePresent) count++
        if (fotoTarjetaPropiedadReversoPresent) count++
        if (fotoSentinel1Present) count++
        if (fotoSentinel2Present) count++

        return count
    }

    /**
     * Obtiene el próximo paso sugerido
     */
    val nextStep: String
        get() = when (state) {
            ExpedienteState.POR_REVISAR -> when {
                completionPercentage < 50 -> "Completar Documentos Requeridos"
                completionPercentage < 100 -> "Subir Documentos Restantes"
                else -> "Verificación de Estados de Ingresos"
            }
            ExpedienteState.INCOMPLETO_EXPEDIENTE -> "Subir: ${missing.firstOrNull()?.replace("_", " ")?.replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase() else c.toString() } ?: "Documentos Faltantes"}"
            ExpedienteState.INCOMPLETO_FASE_FINAL -> "Fase Final: ${missing.firstOrNull()?.replace("_", " ")?.replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase() else c.toString() } ?: "Pendiente de Aprobación"}"
            ExpedienteState.COMPLETO -> "Esperando Firma Digital del Gerente"
            ExpedienteState.APROBADO_SIN_DESEMBOLSO -> "Expediente Aprobado - Pendiente de Desembolso"
            ExpedienteState.RECHAZADO -> "Revisar Motivo de Rechazo"
        }

    /**
     * Cantidad de documentos faltantes
     */
    val missingCount: Int
        get() = missing.size

    /**
     * Resumen de documentos faltantes (máximo 3)
     */
    val missingSummary: String
        get() = when {
            missing.isEmpty() -> "Todos los documentos subidos"
            missing.size <= 3 -> missing.joinToString(", ") {
                it.replace("foto_", "")
                  .replace("_", " ")
                  .replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase() else c.toString() }
            }
            else -> "${missing.take(2).joinToString(", ") { 
                it.replace("foto_", "")
                  .replace("_", " ")
                  .replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase() else c.toString() }
            }} +${missing.size - 2} más"
        }
}
