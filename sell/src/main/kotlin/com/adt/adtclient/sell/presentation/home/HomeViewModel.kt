package com.adt.adtclient.sell.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.domain.model.Expediente
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryByAsesoraUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val recentActiveFiles: List<Expediente> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel(
    private val asesoraId: Int,
    private val getExpedienteSummaryByAsesoraUseCase: GetExpedienteSummaryByAsesoraUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadRecentActiveFiles()
    }

    private fun loadRecentActiveFiles() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val result = getExpedienteSummaryByAsesoraUseCase(asesoraId)

            result.fold(
                onSuccess = { expedientes ->
                    // Filtrar solo expedientes activos (incompleto o por_revisar)
                    val activeFiles = expedientes
                        .filter { it.state.isActive() }
                        .sortedByDescending { it.fecha }
                        .take(3) // Solo mostrar los 3 más recientes

                    _uiState.value = _uiState.value.copy(
                        recentActiveFiles = activeFiles,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
            )
        }
    }

    fun refreshFiles() {
        loadRecentActiveFiles()
    }
}
