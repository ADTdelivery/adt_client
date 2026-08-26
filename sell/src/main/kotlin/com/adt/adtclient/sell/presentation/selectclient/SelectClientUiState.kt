package com.adt.adtclient.sell.presentation.selectclient

import com.adt.adtclient.sell.domain.model.PartnerSearchResult

data class SelectClientUiState(
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<PartnerSearchResult> = emptyList(),
    val errorMessage: String? = null,
    val selectedPartner: PartnerSearchResult? = null,  // Store full partner info
    val showTotalCount: Boolean = false,
    val partnerNeedsUpdate: PartnerSearchResult? = null  // Partner que necesita completar datos
)
