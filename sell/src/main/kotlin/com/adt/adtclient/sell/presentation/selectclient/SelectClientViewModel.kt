package com.adt.adtclient.sell.presentation.selectclient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.domain.model.PartnerSearchResult
import com.adt.adtclient.sell.domain.model.PartnerValidator
import com.adt.adtclient.sell.domain.usecase.SearchPartnerByDniUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SelectClientViewModel(private val searchPartnerByDniUseCase: SearchPartnerByDniUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow(SelectClientUiState())
    val uiState: StateFlow<SelectClientUiState> = _uiState.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            errorMessage = null
        )

        // Auto-search cuando hay 5+ dígitos
        if (query.length >= 5) {
            searchPartners()
        } else if (query.length < 5) {
            // Limpiar resultados si hay menos de 5 dígitos
            _uiState.value = _uiState.value.copy(
                searchResults = emptyList(),
                showTotalCount = false
            )
        }
    }

    fun searchPartners() {
        val query = _uiState.value.searchQuery
        if (query.length < 5) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Debe ingresar al menos 5 dígitos"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSearching = true, errorMessage = null)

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
                        showTotalCount = partners.isNotEmpty()
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Error al buscar clientes",
                        searchResults = emptyList(),
                        showTotalCount = false
                    )
                }
            )
        }
    }

    fun onClientSelected(partner: PartnerSearchResult) {
        // Limpiar estados previos
        _uiState.value = _uiState.value.copy(
            selectedPartner = null,
            partnerNeedsUpdate = null
        )

        // Validar si tiene todos los campos obligatorios
        val hasAllFields = PartnerValidator.hasAllRequiredFields(partner)

        if (hasAllFields) {
            // Cliente completo, continuar a Select Vehicle
            _uiState.value = _uiState.value.copy(selectedPartner = partner)
        } else {
            // Cliente incompleto, necesita completar datos
            val missingFields = PartnerValidator.getMissingFields(partner)
            println("DEBUG: Cliente ${partner.name} incompleto. Campos faltantes: $missingFields")
            _uiState.value = _uiState.value.copy(partnerNeedsUpdate = partner)
        }
    }
}
