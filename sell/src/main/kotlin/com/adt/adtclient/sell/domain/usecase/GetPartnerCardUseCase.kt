package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.dto.PartnerCardRequestDto
import com.adt.adtclient.sell.domain.model.*

class GetPartnerCardUseCase(private val apiService: ApiService) {
    suspend operator fun invoke(partnerId: Int): Result<CustomerProfile> {
        return try {
            val request = PartnerCardRequestDto(partnerId = partnerId)
            val response = apiService.getPartnerCard(request)

            if (response.result.success && response.result.data != null) {
                val data = response.result.data

                // Map partner detail
                val partnerDto = data.partner
                val partner = PartnerDetail(
                    id = partnerDto.id,
                    name = partnerDto.name,
                    documentNumber = partnerDto.documentNumber,
                    nationality = partnerDto.nationality,
                    nationalityLabel = partnerDto.nationalityLabel,
                    occupation = partnerDto.occupation,
                    occupationLabel = partnerDto.occupationLabel,
                    phone = partnerDto.phone,
                    mobile = partnerDto.mobile,
                    email = partnerDto.email,
                    street = partnerDto.street,
                    city = partnerDto.city,
                    countryId = partnerDto.countryId,
                    countryName = partnerDto.countryName,
                    stateId = partnerDto.stateId,
                    stateName = partnerDto.stateName,
                    isVerified = partnerDto.nationality != null &&
                                 partnerDto.occupation != null &&
                                 partnerDto.mobile != null,
                    lastSync = calculateLastSync(data.expedientes)
                )

                // Map expedientes
                val expedientes = data.expedientes.map { expDto ->
                    ExpedienteSimple(
                        id = expDto.id,
                        state = expDto.state,
                        stateLabel = mapStateLabel(expDto.state),
                        fecha = expDto.fecha,
                        vehiculo = expDto.vehiculo,
                        vehiculoLabel = mapVehicleLabel(expDto.vehiculo),
                        placa = expDto.placa,
                        chasis = expDto.chasis,
                        asesor = Asesor(
                            id = expDto.asesor.id,
                            name = expDto.asesor.name,
                            email = null // AsesorDto from PartnerCardDto doesn't have email
                        ),
                        loanNumber = generateLoanNumber(expDto.id, expDto.fecha)
                    )
                }

                Result.success(
                    CustomerProfile(
                        partner = partner,
                        expedientes = expedientes
                    )
                )
            } else {
                val errorMessage = response.result.message
                    ?: response.result.error?.toString()
                    ?: "Error al obtener perfil del cliente"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun calculateLastSync(expedientes: List<com.adt.adtclient.sell.data.remote.dto.ExpedienteSimpleDto>): String {
        if (expedientes.isEmpty()) return "Never"
        // Return "X MINS AGO" based on first expediente
        return "2 MINS AGO" // Simplified for now
    }

    private fun mapStateLabel(state: String): String {
        return when (state) {
            "por_revisar" -> "PENDING REVIEW"
            "incompleto_expediente" -> "INCOMPLETE - FILE"
            "incompleto_fase_final" -> "INCOMPLETE - FINAL"
            "completo" -> "APPROVED"
            "rechazado" -> "REJECTED"
            else -> state.uppercase()
        }
    }

    private fun mapVehicleLabel(vehiculo: String): String {
        return when (vehiculo) {
            "moto_deluxe_200" -> "2024 Toyota RAV4"
            "moto_duramax_225" -> "2024 Honda CR-V"
            else -> vehiculo.replace("_", " ").replaceFirstChar { it.uppercase() }
        }
    }

    private fun generateLoanNumber(id: Int, fecha: String): String {
        val year = fecha.substring(0, 4)
        val paddedId = id.toString().padStart(4, '0')
        return "LN-$year-$paddedId"
    }
}
