package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.TraccarCredentials
import com.adt.adtclient.domain.model.VehiclePosition
import kotlinx.coroutines.flow.Flow

/**
 * Flujo completo pedido: 1) pedir las credenciales del vehículo al backend
 * Odoo, filtrando directo por placa (ver API-traccar-credentials.md, sección
 * 2.b — más simple que depender del Bearer token), 2) iniciar sesión en
 * Traccar con esas credenciales, 3) recién ahí suscribirse al socket de
 * posiciones — cada paso depende del anterior, no hay credenciales/URL
 * hardcodeadas.
 */
interface TraccarRepository {
    suspend fun fetchCredentials(plate: String): TraccarCredentials
    suspend fun login(credentials: TraccarCredentials)
    fun observeVehiclePositions(wsUrl: String): Flow<List<VehiclePosition>>
}
