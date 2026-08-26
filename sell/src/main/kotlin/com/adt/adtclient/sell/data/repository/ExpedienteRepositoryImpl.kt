package com.adt.adtclient.sell.data.repository

import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.dto.CreateExpedienteRequestDto
import com.adt.adtclient.sell.data.remote.dto.ExpedienteValsDto
import com.adt.adtclient.sell.domain.repository.ExpedienteRepository

class ExpedienteRepositoryImpl(private val apiService: ApiService) : ExpedienteRepository {
    override suspend fun createExpediente(
        clienteId: Int,
        vehiculo: String,
        asesoraId: Int,
        documents: Map<String, String?>,
        additionalData: Map<String, String?>
    ): Result<Int> {
        return try {
            val vals = ExpedienteValsDto(
                clienteId = clienteId,
                vehiculo = vehiculo,
                asesoraId = asesoraId,
                state = "por_revisar",
                // Documentos
                fotoDniFrente = documents["foto_dni_frente"],
                fotoDniReverso = documents["foto_dni_reverso"],
                fotoCeFrente = documents["foto_ce_frente"],
                fotoCeReverso = documents["foto_ce_reverso"],
                fotoPasaporteFrente = documents["foto_pasaporte_frente"],
                fotoPasaporteReverso = documents["foto_pasaporte_reverso"],
                fotoLicencia = documents["foto_licencia"],
                fotoRecibo = documents["foto_recibo"],
                fotoSentinel1 = documents["foto_sentinel_1"],
                fotoSentinel2 = documents["foto_sentinel_2"],
                fotoMoto = documents["foto_moto"],
                fotoSoat = documents["foto_soat"],
                fotoTarjetaPropiedadFrente = documents["foto_tarjeta_propiedad_frente"],
                fotoTarjetaPropiedadReverso = documents["foto_tarjeta_propiedad_reverso"],
                fotoLugarTrabajo = documents["foto_lugar_trabajo"],
                fotoLugarNegocio = documents["foto_lugar_negocio"],
                fotoBoletas = documents["foto_boletas"],
                fotoEstadoCuenta = documents["foto_estado_cuenta"],
                fotoUbicacionActual = documents["foto_ubicacion_actual"],
                fotoFachadaDomicilio = documents["foto_fachada_domicilio"],
                fotoContratoAlquiler = documents["foto_contrato_alquiler"],
                // Datos adicionales
                gananciaDiariaMensual = additionalData["ganancia_diaria_mensual"],
                tiempoTrabajando = additionalData["tiempo_trabajando"],
                motoEmpresa = additionalData["moto_empresa"],
                motoPropiedad = additionalData["moto_propiedad"],
                gananciaDiariaMensualNo = additionalData["ganancia_diaria_mensual_no"],
                tiempoTrabajandoNo = additionalData["tiempo_trabajando_no"],
                tipoVivienda = additionalData["tipo_vivienda"],
                propietarioContacto = additionalData["propietario_contacto"],
                tiempoViviendo = additionalData["tiempo_viviendo"],
                ref1Name = additionalData["ref_1_name"],
                ref1Phone = additionalData["ref_1_phone"],
                ref1Vinculo = additionalData["ref_1_vinculo"],
                ref2Name = additionalData["ref_2_name"],
                ref2Phone = additionalData["ref_2_phone"],
                ref2Vinculo = additionalData["ref_2_vinculo"],
                ref3Name = additionalData["ref_3_name"],
                ref3Phone = additionalData["ref_3_phone"],
                ref3Vinculo = additionalData["ref_3_vinculo"],
                ref4Name = additionalData["ref_4_name"],
                ref4Phone = additionalData["ref_4_phone"],
                ref4Vinculo = additionalData["ref_4_vinculo"]
            )

            val request = CreateExpedienteRequestDto(vals)
            val response = apiService.createExpediente(request)

            if (response.result.success && response.result.data != null) {
                Result.success(response.result.data.id)
            } else {
                val errorMessage = response.result.message
                    ?: response.result.error?.toString()
                    ?: "Failed to create expediente"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
