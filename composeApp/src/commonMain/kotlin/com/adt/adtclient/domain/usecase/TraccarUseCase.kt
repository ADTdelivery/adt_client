package com.adt.adtclient.domain.usecase

import com.adt.adtclient.domain.model.VehiclePosition
import com.adt.adtclient.domain.repository.TraccarRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/**
 * Orquesta el flujo pedido, en orden y sin saltarse pasos: 1) pedir al
 * backend Odoo las credenciales Traccar del vehículo, filtrando directo por
 * `plate` (ver API-traccar-credentials.md, sección 2.b — más simple que
 * depender del Bearer token), 2) recién con esas credenciales iniciar sesión
 * contra el servidor Traccar que indiquen, 3) recién ahí abrir el socket y
 * emitir las posiciones en vivo. Ya no hay credenciales ni URL fija
 * hardcodeadas en la app — antes de este cambio se usaba una cuenta Traccar
 * compartida fija (ver memoria del proyecto, traccar_vehicle_tracking.md).
 */
class TraccarUseCase(
    private val traccarRepository: TraccarRepository
) {
    operator fun invoke(plate: String): Flow<List<VehiclePosition>> = flow {
        val credentials = traccarRepository.fetchCredentials(plate)
        traccarRepository.login(credentials)
        emitAll(traccarRepository.observeVehiclePositions(credentials.traccarWsUrl))
    }
}
