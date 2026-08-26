package com.adt.adtclient.sell.presentation.loantracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryByAsesoraUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * ViewModel para Loan File Tracking
 */
class LoanTrackingViewModel(
    private val asesoraId: Int,
    private val getExpedienteSummaryByAsesoraUseCase: GetExpedienteSummaryByAsesoraUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoanTrackingUiState())
    val uiState: StateFlow<LoanTrackingUiState> = _uiState.asStateFlow()

    init {
        loadExpedientes()
    }

    /**
     * Carga los expedientes desde el backend
     */
    fun loadExpedientes() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                syncStatus = SyncStatus.SYNCING
            )

            val result = getExpedienteSummaryByAsesoraUseCase(asesoraId)

            result.fold(
                onSuccess = { expedientes ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        allExpedientes = expedientes,
                        filteredExpedientes = expedientes,
                        lastUpdated = getLastUpdatedText(),
                        syncStatus = SyncStatus.SYNCED
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Error al cargar expedientes",
                        syncStatus = SyncStatus.ERROR
                    )
                }
            )
        }
    }

    /**
     * Refresca los expedientes (pull-to-refresh)
     */
    fun refreshExpedientes() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isRefreshing = true,
                syncStatus = SyncStatus.SYNCING
            )

            val result = getExpedienteSummaryByAsesoraUseCase(asesoraId)

            result.fold(
                onSuccess = { expedientes ->
                    _uiState.value = _uiState.value.copy(
                        isRefreshing = false,
                        allExpedientes = expedientes,
                        filteredExpedientes = applySearchFilter(expedientes, _uiState.value.searchQuery),
                        lastUpdated = getLastUpdatedText(),
                        syncStatus = SyncStatus.SYNCED,
                        errorMessage = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isRefreshing = false,
                        errorMessage = error.message ?: "Error al refrescar",
                        syncStatus = SyncStatus.ERROR
                    )
                }
            )
        }
    }

    /**
     * Cambia el tab seleccionado
     */
    fun onTabSelected(tab: TrackingTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    /**
     * Busca expedientes por nombre de cliente o ID
     */
    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            filteredExpedientes = applySearchFilter(_uiState.value.allExpedientes, query)
        )
    }

    /**
     * Limpia la búsqueda
     */
    fun onClearSearch() {
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            filteredExpedientes = _uiState.value.allExpedientes
        )
    }

    /**
     * Navega a los detalles de un expediente
     */
    fun onExpedienteClick(expedienteId: Int) {
        // TODO: Implementar navegación a detalles
        // Placeholder para navegación
    }

    /**
     * Aplica el filtro de búsqueda
     */
    private fun applySearchFilter(expedientes: List<com.adt.adtclient.sell.domain.model.Expediente>, query: String): List<com.adt.adtclient.sell.domain.model.Expediente> {
        if (query.isBlank()) return expedientes

        val lowerQuery = query.lowercase()
        return expedientes.filter { expediente ->
            expediente.clienteName.lowercase().contains(lowerQuery) ||
            expediente.odooId.lowercase().contains(lowerQuery) ||
            expediente.clienteId.documentNumber?.lowercase()?.contains(lowerQuery) == true
        }
    }

    /**
     * Obtiene el texto de última actualización
     */
    private fun getLastUpdatedText(): String {
        val now = Calendar.getInstance().time
        val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return "LAST UPDATED ${formatter.format(now).uppercase()}"
    }
}
