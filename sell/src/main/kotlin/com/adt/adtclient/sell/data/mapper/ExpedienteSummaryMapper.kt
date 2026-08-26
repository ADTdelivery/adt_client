package com.adt.adtclient.sell.data.mapper

import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryDataDto
import com.adt.adtclient.sell.domain.model.Expediente
import com.adt.adtclient.sell.domain.model.ExpedienteState
import com.adt.adtclient.sell.domain.model.Cliente
import com.adt.adtclient.sell.domain.model.Asesor

/**
 * Mapper para convertir ExpedienteSummaryDataDto a Expediente
 */
object ExpedienteSummaryMapper {

    fun toExpediente(dto: ExpedienteSummaryDataDto): Expediente {
        // Extraer documentos de identidad
        val identity = dto.identity ?: emptyMap()
        val isDniPresent = checkDocPresent(identity, "dni_frente") && checkDocPresent(identity, "dni_reverso")
        val isCePresent = checkDocPresent(identity, "ce_frente") && checkDocPresent(identity, "ce_reverso")
        val isPasaportePresent = checkDocPresent(identity, "pasaporte_frente") && checkDocPresent(identity, "pasaporte_reverso")

        return Expediente(
            id = dto.meta.expedienteId,
            state = ExpedienteState.fromString(dto.meta.state),
            clienteId = Cliente(
                id = dto.meta.cliente.id,
                name = dto.meta.cliente.nombreCompleto,
                documentNumber = dto.meta.cliente.numeroDocumento,
                nationality = dto.meta.cliente.nacionalidad,
                nationalityLabel = dto.meta.cliente.nacionalidadLabel,
                occupation = dto.meta.cliente.ocupacion,
                occupationLabel = dto.meta.cliente.ocupacionLabel,
                phone = dto.meta.cliente.phone,
                mobile = dto.meta.cliente.mobile,
                email = dto.meta.cliente.correoElectronico,
                street = dto.meta.cliente.direccionDomicilio,
                city = dto.meta.cliente.ciudadDistrito,
                stateId = dto.meta.cliente.departamentoProvincia,
                maritalStatus = dto.meta.cliente.estadoCivil,
                maritalStatusLabel = dto.meta.cliente.estadoCivilLabel,
                childrenCount = dto.meta.cliente.numeroHijos
            ),
            asesoraId = Asesor(
                id = dto.meta.asesoraSummaryDto.id,
                name = dto.meta.asesoraSummaryDto.nombre,
                email = dto.meta.asesoraSummaryDto.email
            ),
            fecha = dto.meta.fecha,
            fechaRechazo = null, // No viene en el summary
            motivoRechazo = null, // No viene en el summary
            vehiculo = dto.ingresos?.vehiculo?.value ?: "",
            clienteNationality = dto.meta.cliente.nacionalidadLabel,
            clienteOccupation = dto.meta.cliente.ocupacionLabel,
            missing = emptyList(), // No se usa más

            // Documentos de identidad
            fotoDniFrentePresent = checkDocPresent(identity, "dni_frente"),
            fotoDniReversoPresent = checkDocPresent(identity, "dni_reverso"),
            fotoCeFrentePresent = checkDocPresent(identity, "ce_frente"),
            fotoCeReversoPresent = checkDocPresent(identity, "ce_reverso"),
            fotoPasaporteFrentePresent = checkDocPresent(identity, "pasaporte_frente"),
            fotoPasaporteReversoPresent = checkDocPresent(identity, "pasaporte_reverso"),
            fotoLicenciaPresent = dto.licencia?.present ?: false,

            // Documentos de vivienda
            fotoViviendaPresent = false, // No viene en el summary
            fotoUbicacionActualPresent = dto.vivienda?.fotoUbicacionActual?.present ?: false,
            fotoFachadaDomicilioPresent = dto.vivienda?.fotoFachadaDomicilio?.present ?: false,
            fotoContratoAlquilerPresent = dto.vivienda?.fotoContratoAlquiler?.present ?: false,
            tipoVivienda = dto.vivienda?.tipoVivienda?.value?.toString(),
            tipoViviendaLabel = dto.vivienda?.tipoVivienda?.label,
            tiempoViviendo = dto.vivienda?.tiempoViviendo?.value?.toString(),
            propietarioContacto = dto.vivienda?.propietarioContacto?.value?.toString(),

            // Documentos de ingresos
            fotoIngresosPresent = false, // No viene en el summary
            fotoReciboPresent = dto.recibo?.present ?: false,
            fotoMotoPresent = dto.ingresos?.fotoMoto?.present ?: false,
            fotoSoatPresent = dto.ingresos?.fotoSoat?.present ?: false,
            fotoTarjetaPropiedadFrentePresent = dto.ingresos?.fotoTarjetaFrente?.present ?: false,
            fotoTarjetaPropiedadReversoPresent = dto.ingresos?.fotoTarjetaReverso?.present ?: false,
            fotoLugarTrabajoPresent = false, // No viene en el summary
            fotoLugarNegocioPresent = false, // No viene en el summary
            fotoBoletasPresent = false, // No viene en el summary
            fotoEstadoCuentaPresent = false, // No viene en el summary

            // Sentinel
            fotoSentinel1Present = checkSentinelPresent(dto.sentinel, "sentinel_1"),
            fotoSentinel2Present = checkSentinelPresent(dto.sentinel, "sentinel_2"),

            // Referencias
            ref1Name = parseRefValue(dto.referencias?.ref1?.name),
            ref2Name = parseRefValue(dto.referencias?.ref2?.name),
            ref3Name = parseRefValue(dto.referencias?.ref3?.name),
            ref4Name = parseRefValue(dto.referencias?.ref4?.name)
        )
    }

    fun toExpedienteList(dtos: List<ExpedienteSummaryDataDto>): List<Expediente> {
        return dtos.map { toExpediente(it) }
    }

    /**
     * Verifica si un documento está presente en el map de identity
     */
    private fun checkDocPresent(identity: Map<String, Any>, key: String): Boolean {
        val doc = identity[key] as? Map<*, *> ?: return false
        return doc["present"] as? Boolean ?: false
    }

    /**
     * Verifica si un sentinel está presente
     */
    private fun checkSentinelPresent(sentinel: Map<String, Any>?, key: String): Boolean {
        if (sentinel == null) return false
        val doc = sentinel[key] as? Map<*, *> ?: return false
        return doc["present"] as? Boolean ?: false
    }

    /**
     * Parsea valores de referencias que pueden ser false o String
     */
    private fun parseRefValue(value: Any?): String? {
        return when (value) {
            is String -> value
            is Boolean -> if (value) null else null
            false -> null
            else -> null
        }
    }
}
