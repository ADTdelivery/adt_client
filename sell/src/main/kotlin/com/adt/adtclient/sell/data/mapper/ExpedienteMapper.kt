package com.adt.adtclient.sell.data.mapper

import com.adt.adtclient.sell.data.remote.dto.ExpedienteDto
import com.adt.adtclient.sell.domain.model.Expediente
import com.adt.adtclient.sell.domain.model.ExpedienteState
import com.adt.adtclient.sell.domain.model.Cliente
import com.adt.adtclient.sell.domain.model.Asesor

/**
 * Mapper para convertir ExpedienteDto a Expediente
 */
object ExpedienteMapper {

    fun toExpediente(dto: ExpedienteDto): Expediente {
        return Expediente(
            id = dto.id,
            state = ExpedienteState.fromString(dto.state),
            clienteId = Cliente(
                id = dto.clienteId?.id ?: 0,
                name = dto.clienteId?.name ?: "Cliente Desconocido",
                documentNumber = dto.cliente?.documentNumber,
                nationality = dto.cliente?.nationality,
                nationalityLabel = null,
                occupation = dto.cliente?.occupation,
                occupationLabel = null,
                phone = dto.cliente?.phone,
                mobile = dto.cliente?.mobile,
                email = dto.cliente?.email,
                street = dto.cliente?.street,
                city = dto.cliente?.city,
                stateId = dto.cliente?.stateId,
                maritalStatus = dto.cliente?.maritalStatus,
                maritalStatusLabel = null,
                childrenCount = dto.cliente?.childrenCount
            ),
            asesoraId = Asesor(
                id = dto.asesoraId?.id ?: 0,
                name = dto.asesoraId?.name ?: "Asesora Desconocida",
                email = dto.asesor?.email
            ),
            fecha = dto.fecha,
            fechaRechazo = parseStringOrFalse(dto.fechaRechazo),
            motivoRechazo = parseStringOrFalse(dto.motivoRechazo),
            vehiculo = dto.vehiculo,
            clienteNationality = dto.clienteNationality,
            clienteOccupation = dto.clienteOccupation,
            missing = dto.missing ?: emptyList(),

            // Documentos de identidad
            fotoDniFrentePresent = dto.fotoDniFrentePresent,
            fotoDniReversoPresent = dto.fotoDniReversoPresent,
            fotoCeFrentePresent = dto.fotoCeFrentePresent,
            fotoCeReversoPresent = dto.fotoCeReversoPresent,
            fotoPasaporteFrentePresent = dto.fotoPasaporteFrentePresent,
            fotoPasaporteReversoPresent = dto.fotoPasaporteReversoPresent,
            fotoLicenciaPresent = dto.fotoLicenciaPresent,

            // Documentos de vivienda
            fotoViviendaPresent = dto.fotoViviendaPresent,
            fotoUbicacionActualPresent = dto.fotoUbicacionActualPresent,
            fotoFachadaDomicilioPresent = dto.fotoFachadaDomicilioPresent,
            fotoContratoAlquilerPresent = dto.fotoContratoAlquilerPresent,

            // Documentos de ingresos
            fotoIngresosPresent = dto.fotoIngresosPresent,
            fotoReciboPresent = dto.fotoReciboPresent,
            fotoMotoPresent = dto.fotoMotoPresent,
            fotoSoatPresent = dto.fotoSoatPresent,
            fotoTarjetaPropiedadFrentePresent = dto.fotoTarjetaPropiedadFrentePresent,
            fotoTarjetaPropiedadReversoPresent = dto.fotoTarjetaPropiedadReversoPresent,
            fotoLugarTrabajoPresent = dto.fotoLugarTrabajoPresent,
            fotoLugarNegocioPresent = dto.fotoLugarNegocioPresent,
            fotoBoletasPresent = dto.fotoBoletasPresent,
            fotoEstadoCuentaPresent = dto.fotoEstadoCuentaPresent,

            // Sentinel
            fotoSentinel1Present = dto.fotoSentinel1Present,
            fotoSentinel2Present = dto.fotoSentinel2Present,

            // Referencias
            ref1Name = parseStringOrFalse(dto.ref1Name),
            ref2Name = parseStringOrFalse(dto.ref2Name),
            ref3Name = parseStringOrFalse(dto.ref3Name),
            ref4Name = parseStringOrFalse(dto.ref4Name)
        )
    }

    fun toExpedienteList(dtos: List<ExpedienteDto>): List<Expediente> {
        return dtos.map { toExpediente(it) }
    }

    /**
     * Helper para parsear campos que pueden ser false o String
     */
    private fun parseStringOrFalse(value: Any?): String? {
        return when (value) {
            is String -> value
            is Boolean -> if (value) null else null
            false -> null
            else -> null
        }
    }
}
