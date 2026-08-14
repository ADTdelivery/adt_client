package com.adt.adtclient.feature.incidentreport.sync

import com.adt.adtclient.core.network.NetworkMonitor
import com.adt.adtclient.domain.repository.IncidentReportRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * "Worker de sincronización en segundo plano" del flujo de reportes de
 * incidentes (secc. 4 de app-logica-movil-kmp.md), adaptado a lo que este
 * proyecto tiene disponible: el proyecto no tiene WorkManager ni
 * BGTaskScheduler configurados todavía, así que esto sincroniza mientras el
 * proceso de la app está vivo — al recuperar conectividad (vía
 * [NetworkMonitor], ya usado por el diálogo "Sin conexión" del resto de la
 * app) y bajo demanda ("reintentar ahora"). No hay sync real en background
 * del SO con la app cerrada; si eso se vuelve un requisito, hace falta sumar
 * WorkManager (Android) / BGTaskScheduler (iOS).
 *
 * Un único singleton vía Koin; `start()` es idempotente para poder llamarse
 * desde cualquier pantalla que use el flujo sin duplicar el listener de red.
 */
class IncidentReportSyncCoordinator(
    private val repository: IncidentReportRepository,
    private val networkMonitor: NetworkMonitor
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var started = false

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    fun start() {
        if (started) return
        started = true
        scope.launch {
            // StateFlow ya conflacia valores repetidos — no hace falta distinctUntilChanged().
            networkMonitor.isConnected.collect { connected -> if (connected) syncNow() }
        }
    }

    /** Botón "reintentar ahora" (secc. 4.5) o cualquier disparo puntual (p. ej. al abrir "mis reportes"). */
    fun syncNow() {
        if (_isSyncing.value) return
        scope.launch {
            _isSyncing.value = true
            try {
                repository.sincronizarPendientes()
            } finally {
                _isSyncing.value = false
            }
        }
    }
}
