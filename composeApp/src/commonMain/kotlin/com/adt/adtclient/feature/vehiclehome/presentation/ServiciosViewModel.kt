package com.adt.adtclient.feature.vehiclehome.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.toUiState
import com.adt.adtclient.domain.model.Servicio
import com.adt.adtclient.domain.repository.ServiciosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ServiciosViewModel(
    private val serviciosRepository: ServiciosRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Servicio>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Servicio>>> = _uiState.asStateFlow()

    fun loadServicios() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = serviciosRepository.getServicios().toUiState()
        }
    }
}
