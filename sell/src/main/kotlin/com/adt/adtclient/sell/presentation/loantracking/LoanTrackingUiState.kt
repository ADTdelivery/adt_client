package com.adt.adtclient.sell.presentation.loantracking

import com.adt.adtclient.sell.domain.model.Expediente

/**
 * Estado de la UI de Loan File Tracking
 */
data class LoanTrackingUiState(
    // Tab seleccionado
    val selectedTab: TrackingTab = TrackingTab.ACTIVE,

    // Lista completa de expedientes
    val allExpedientes: List<Expediente> = emptyList(),

    // Expedientes filtrados por búsqueda
    val filteredExpedientes: List<Expediente> = emptyList(),

    // Query de búsqueda
    val searchQuery: String = "",

    // Estados de carga
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,

    // Última actualización
    val lastUpdated: String = "",

    // Info de sincronización
    val syncStatus: SyncStatus = SyncStatus.SYNCING
) {
    /**
     * Obtiene expedientes activos (por_revisar + incompleto)
     */
    val activeExpedientes: List<Expediente>
        get() = filteredExpedientes.filter { it.state.isActive() }
            .sortedWith(
                compareByDescending<Expediente> { it.state.ordinal } // Incompleto primero
                    .thenBy { it.fecha } // Más antiguos primero
            )

    /**
     * Obtiene expedientes en historial (completo + rechazado)
     */
    val historyExpedientes: List<Expediente>
        get() = filteredExpedientes.filter { it.state.isHistory() }
            .sortedByDescending { it.fecha } // Más recientes primero

    /**
     * Obtiene los expedientes a mostrar según el tab seleccionado
     */
    val displayExpedientes: List<Expediente>
        get() = when (selectedTab) {
            TrackingTab.ACTIVE -> activeExpedientes
            TrackingTab.HISTORY -> historyExpedientes
        }

    /**
     * Cuenta de expedientes activos
     */
    val activeCount: Int
        get() = allExpedientes.count { it.state.isActive() }

    /**
     * Cuenta de expedientes en historial
     */
    val historyCount: Int
        get() = allExpedientes.count { it.state.isHistory() }

    /**
     * Si hay expedientes vacíos en el tab actual
     */
    val isEmpty: Boolean
        get() = displayExpedientes.isEmpty() && !isLoading

    /**
     * Si está sincronizando
     */
    val isSyncing: Boolean
        get() = syncStatus == SyncStatus.SYNCING
}

/**
 * Tabs de la pantalla
 */
enum class TrackingTab {
    ACTIVE,
    HISTORY
}

/**
 * Estado de sincronización con Odoo
 */
enum class SyncStatus(val displayText: String) {
    SYNCING("SINCRONIZANDO CON ODOO ERP"),
    SYNCED("SINCRONIZADO"),
    ERROR("ERROR DE SINCRONIZACIÓN")
}
