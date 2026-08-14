package com.adt.adtclient.data.local

import com.adt.adtclient.data.dto.CategoriaDto
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.domain.model.incidentreport.Categoria
import com.adt.adtclient.domain.model.incidentreport.ReporteBorrador
import com.adt.adtclient.util.nowEpochMillis
import com.russhwolf.settings.Settings
import com.russhwolf.settings.get
import com.russhwolf.settings.set
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Persistencia local del flujo de reportes de incidentes: la cola offline
 * (secc. 4 de app-logica-movil-kmp.md) y el cache del catálogo de categorías
 * (secc. 3, paso 0). El proyecto no tiene una base embebida tipo SQLDelight
 * todavía, así que se apoya en multiplatform-settings guardando JSON — igual
 * mecanismo que [com.adt.adtclient.core.storage.SessionManager] usa para
 * datos simples, aquí extendido a una lista.
 *
 * Es la única fuente de verdad de la cola: el repositorio nunca mantiene
 * estado en memoria aparte, todo pasa por acá para sobrevivir a que el
 * usuario cierre y reabra la app a mitad de un envío (requisito explícito
 * de la secc. 3, paso 1).
 */
class IncidentReportLocalStore(private val settings: Settings) {

    companion object {
        private const val KEY_REPORTES = "incident_reports_queue_v1"
        private const val KEY_CATEGORIAS = "incident_categorias_cache_v1"
        private const val KEY_CATEGORIAS_FETCHED_AT_MS = "incident_categorias_cache_fetched_at_ms"
    }

    private val json = Json { ignoreUnknownKeys = true }

    private val _reportes = MutableStateFlow(loadReportes())
    val reportesFlow: StateFlow<List<ReporteBorrador>> = _reportes.asStateFlow()

    fun getAll(): List<ReporteBorrador> = _reportes.value

    fun get(localId: String): ReporteBorrador? = _reportes.value.firstOrNull { it.localId == localId }

    /** Inserta o reemplaza por `localId`; los nuevos borradores quedan primero. */
    fun upsert(reporte: ReporteBorrador) {
        val current = _reportes.value.toMutableList()
        val idx = current.indexOfFirst { it.localId == reporte.localId }
        if (idx >= 0) current[idx] = reporte else current.add(0, reporte)
        persistReportes(current)
    }

    fun remove(localId: String) {
        persistReportes(_reportes.value.filterNot { it.localId == localId })
    }

    private fun loadReportes(): List<ReporteBorrador> {
        val raw = settings.getStringOrNull(KEY_REPORTES) ?: return emptyList()
        return runCatching {
            json.decodeFromString<List<ReporteBorradorLocalDto>>(raw).map { it.toDomain() }
        }.getOrDefault(emptyList())
    }

    private fun persistReportes(list: List<ReporteBorrador>) {
        _reportes.value = list
        settings[KEY_REPORTES] = json.encodeToString(list.map { it.toLocalDto() })
    }

    // ---- Cache de categorías (secc. 3, paso 0: "cachear para poder iniciar
    // un reporte incluso sin conexión; refrescar en cada arranque si hay red") ----

    fun getCachedCategorias(): List<Categoria>? {
        val raw = settings.getStringOrNull(KEY_CATEGORIAS) ?: return null
        return runCatching { json.decodeFromString<List<CategoriaDto>>(raw).map { it.toDomain() } }.getOrNull()
    }

    fun cacheCategorias(categorias: List<CategoriaDto>) {
        settings[KEY_CATEGORIAS] = json.encodeToString(categorias)
        settings[KEY_CATEGORIAS_FETCHED_AT_MS] = nowEpochMillis()
    }
}
