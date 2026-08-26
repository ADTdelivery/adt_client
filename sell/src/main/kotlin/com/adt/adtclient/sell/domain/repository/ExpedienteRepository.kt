package com.adt.adtclient.sell.domain.repository

interface ExpedienteRepository {
    suspend fun createExpediente(
        clienteId: Int,
        vehiculo: String,
        asesoraId: Int,
        documents: Map<String, String?>,
        additionalData: Map<String, String?>
    ): Result<Int>
}
