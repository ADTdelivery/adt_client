package com.adt.adtclient.feature.incidentreport.presentation

import com.adt.adtclient.core.ui.theme.Brand100
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.ErrorLight
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray700
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.SuccessLight
import com.adt.adtclient.core.ui.theme.WarningDark
import com.adt.adtclient.core.ui.theme.WarningLight
import com.adt.adtclient.domain.model.incidentreport.EstadoReporte
import com.adt.adtclient.domain.model.incidentreport.Prioridad
import com.adt.adtclient.util.nowEpochMillis
import com.adt.adtclient.util.parseIsoInstantToEpochMillis

/**
 * Mapeo semántico único de [EstadoReporte]/[Prioridad] a etiqueta + color, y
 * formato de fecha relativa — usado por las tarjetas del feed público
 * (`IncidentReportListScreen`). Centralizado acá para que "en atención" o
 * "prioridad alta" tengan siempre el mismo color en toda la pantalla, en vez
 * de que cada tarjeta arme su propia paleta ad hoc.
 */

fun EstadoReporte.label(): String = when (this) {
    EstadoReporte.PENDIENTE -> "Pendiente"
    EstadoReporte.ASIGNADO -> "Asignado"
    EstadoReporte.EN_ATENCION -> "En atención"
    EstadoReporte.RESUELTO -> "Resuelto"
    EstadoReporte.REASIGNADO -> "Reasignado"
    EstadoReporte.DESCARTADO -> "Descartado"
    EstadoReporte.FALSO_REPORTE -> "Falso reporte"
    EstadoReporte.DESCONOCIDO -> "Desconocido"
}

data class SemanticColor(val background: androidx.compose.ui.graphics.Color, val foreground: androidx.compose.ui.graphics.Color)

fun EstadoReporte.colors(): SemanticColor = when (this) {
    EstadoReporte.PENDIENTE -> SemanticColor(WarningLight, WarningDark)
    EstadoReporte.ASIGNADO, EstadoReporte.REASIGNADO -> SemanticColor(Brand100, Brand900)
    EstadoReporte.EN_ATENCION -> SemanticColor(Brand100, Brand900)
    EstadoReporte.RESUELTO -> SemanticColor(SuccessLight, SuccessDark)
    EstadoReporte.DESCARTADO, EstadoReporte.FALSO_REPORTE -> SemanticColor(NeutralGray200, NeutralGray700)
    EstadoReporte.DESCONOCIDO -> SemanticColor(NeutralGray200, NeutralGray700)
}

fun Prioridad.label(): String = when (this) {
    Prioridad.ALTA -> "Prioridad alta"
    Prioridad.MEDIA -> "Prioridad media"
    Prioridad.BAJA -> "Prioridad baja"
    Prioridad.DESCONOCIDA -> "Prioridad sin definir"
}

fun Prioridad.colors(): SemanticColor = when (this) {
    Prioridad.ALTA -> SemanticColor(ErrorLight, ErrorDark)
    Prioridad.MEDIA -> SemanticColor(WarningLight, WarningDark)
    Prioridad.BAJA -> SemanticColor(SuccessLight, SuccessDark)
    Prioridad.DESCONOCIDA -> SemanticColor(NeutralGray200, NeutralGray700)
}

/** "2026-08-11 14:30" a partir de un ISO-8601 crudo — solo recorta, no reparsea (evita sumar una dependencia de fechas nueva). */
fun formatFullDateTime(iso: String): String =
    iso.replace("T", " ").substringBefore(".").substringBefore("+").removeSuffix("Z")

/** "Hace 5 min" / "Hace 3 h" / "Hace 2 d" — sin librería de fechas nueva, ver util/DateUtils.kt. */
fun formatRelativeTime(iso: String): String {
    val entoncesMs = parseIsoInstantToEpochMillis(iso) ?: return iso
    val diffMs = (nowEpochMillis() - entoncesMs).coerceAtLeast(0)
    val minutos = diffMs / 60_000
    val horas = minutos / 60
    val dias = horas / 24
    return when {
        minutos < 1 -> "Recién"
        minutos < 60 -> "Hace ${minutos} min"
        horas < 24 -> "Hace ${horas} h"
        dias < 30 -> "Hace ${dias} d"
        else -> "Hace más de un mes"
    }
}
