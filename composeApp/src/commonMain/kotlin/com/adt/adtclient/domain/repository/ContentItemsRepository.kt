package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.ContentItem

/** Items de contenido configurable desde Odoo (HU-014, ver API-content-items.md). */
interface ContentItemsRepository {
    suspend fun getContentItems(section: String? = null): Result<List<ContentItem>>
}
