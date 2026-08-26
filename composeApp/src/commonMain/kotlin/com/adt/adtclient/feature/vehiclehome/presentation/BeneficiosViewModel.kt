package com.adt.adtclient.feature.vehiclehome.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.toUiState
import com.adt.adtclient.domain.model.Beneficio
import com.adt.adtclient.domain.repository.BeneficiosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Categoría "Todos" + lo que devuelva backend en `Beneficio.categoria` (spec 3.1: "u otras que defina backend" — no hay una lista fija). */
const val CATEGORIA_TODOS = "Todos"

class BeneficiosViewModel(
    private val beneficiosRepository: BeneficiosRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Beneficio>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Beneficio>>> = _uiState.asStateFlow()

    private val _categoriaSeleccionada = MutableStateFlow(CATEGORIA_TODOS)
    val categoriaSeleccionada: StateFlow<String> = _categoriaSeleccionada.asStateFlow()

    fun loadBeneficios() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = beneficiosRepository.getBeneficios().toUiState()
        }
    }

    fun onCategoriaSelected(categoria: String) {
        _categoriaSeleccionada.value = categoria
    }
}
