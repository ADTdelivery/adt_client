package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.Beneficio
import com.adt.adtclient.domain.repository.BeneficiosRepository

/**
 * `GET /v1/beneficios` — implementado desde 2026-08-25, ver
 * `context/registrar-cliente-servicios-implementados.md` sección 5.
 * Reemplaza al stub local que exponía 3 beneficios de ejemplo (auxilio
 * mecánico/grúa, apoyo legal, plan de salud) — esos 3 items solo existían
 * acá, en el cliente; si Odoo todavía no tiene beneficios cargados, `data`
 * viene `[]` (no es un error, ver doc) y el hub se ve vacío hasta que se
 * carguen desde el backend.
 */
class BeneficiosRepositoryImpl(
    private val apiService: ApiService
) : BeneficiosRepository {

    override suspend fun getBeneficios(): Result<List<Beneficio>> = runCatching {
        val response = apiService.getBeneficios()
        if (response.success) {
            response.data?.map { it.toDomain() } ?: emptyList()
        } else {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido al cargar beneficios"
            )
        }
    }
}
