package com.adt.adtclient.feature.incidentreport.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.domain.model.incidentreport.Categoria
import com.adt.adtclient.domain.repository.IncidentReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Paso 0: catálogo de categorías (secc. 3). Se refresca al entrar si hay red; si no, usa el cache. */
class IncidentCategoriesViewModel(
    private val repository: IncidentReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Categoria>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Categoria>>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load(forceRefresh: Boolean = true) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.getCategorias(forceRefresh).fold(
                onSuccess = { _uiState.value = UiState.Success(it) },
                onFailure = { error ->
                    _uiState.value = UiState.Error(
                        code = "CATEGORIAS_ERROR",
                        message = error.message ?: "No se pudo cargar el catálogo de categorías"
                    )
                }
            )
        }
    }
}
