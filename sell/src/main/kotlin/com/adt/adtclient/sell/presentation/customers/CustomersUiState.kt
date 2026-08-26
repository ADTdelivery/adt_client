package com.adt.adtclient.sell.presentation.customers

import com.adt.adtclient.sell.domain.model.PartnerSearchResult

data class CustomersUiState(
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<PartnerSearchResult> = emptyList(),
    val errorMessage: String? = null,
    val totalCount: Int = 0,
    val showResults: Boolean = false
)
