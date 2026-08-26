package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.domain.repository.ExpedienteRepository

class CreateExpedienteUseCase(private val repository: ExpedienteRepository) {
    suspend operator fun invoke(
        clienteId: Int,
        vehiculo: String,
        asesoraId: Int,
        documents: Map<String, String?>,
        additionalData: Map<String, String?>
    ): Result<Int> {
        return repository.createExpediente(clienteId, vehiculo, asesoraId, documents, additionalData)
    }
}
