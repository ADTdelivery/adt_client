package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.ContentItem
import com.adt.adtclient.domain.repository.ContentItemsRepository

class ContentItemsRepositoryImpl(
    private val apiService: ApiService
) : ContentItemsRepository {

    override suspend fun getContentItems(section: String?): Result<List<ContentItem>> = runCatching {
        val response = apiService.getContentItems(section)
        if (!response.success) {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "No se pudieron cargar los items de contenido"
            )
        }
        // El backend ya ordena por `sequence`, pero se re-ordena acá también
        // por si alguna vez no lo hace — es la garantía barata de que el
        // carrusel siempre respeta el orden configurado en Odoo.
        (response.data?.items ?: emptyList())
            .map { it.toDomain() }
            .sortedBy { it.sequence }
    }
}
