package com.adt.adtclient.sell.presentation.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.domain.usecase.SearchPartnerByDniUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CustomersViewModel(
    private val searchPartnerByDniUseCase: SearchPartnerByDniUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomersUiState())
    val uiState: StateFlow<CustomersUiState> = _uiState.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            errorMessage = null
        )

        // Auto-search cuando hay 5+ dígitos
        if (query.length >= 5) {
            searchCustomers()
        } else if (query.length < 5) {
            // Limpiar resultados si hay menos de 5 dígitos
            _uiState.value = _uiState.value.copy(
                searchResults = emptyList(),
                showResults = false,
                totalCount = 0
            )
        }
    }

    private fun searchCustomers() {
        val query = _uiState.value.searchQuery
        if (query.length < 5) {
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSearching = true,
                errorMessage = null
            )

            val result = try {
                searchPartnerByDniUseCase(query)
            } catch (t: Throwable) {
                Result.failure(t)
            }

            _uiState.value = _uiState.value.copy(isSearching = false)

            result.fold(
                onSuccess = { partners ->
                    _uiState.value = _uiState.value.copy(
                        searchResults = partners,
                        totalCount = partners.size,
                        showResults = partners.isNotEmpty()
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Error al buscar clientes",
                        searchResults = emptyList(),
                        showResults = false,
                        totalCount = 0
                    )
                }
            )
        }
    }

    fun clearSearch() {
        _uiState.value = CustomersUiState()
    }
}
